package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BandwidthClassificationGraphManager<T extends LongIdentifiable>  {

    private static final Logger log = LoggerFactory.getLogger(BandwidthClassificationGraphManager.class);
    private final Map<Integer, Set<WorkProjectSeries>> bandwidthClassificationWorkProjectSeriesMap = new HashMap<>();
    private final Map<Integer, Map<CycleSubspan, Set<WorkProjectSeries>>> cycleSubspanAllocationCache = new HashMap<>();
    private WorkTaskTypeConcurrencySnapshot<T> currentSnapshot = null;
    private final Function<Integer, Integer> workTaskTypeToClassificationIdFunction;

    public BandwidthClassificationGraphManager(Function<Integer, Integer> workTaskTypeToClassificationIdFunction) {
        this.workTaskTypeToClassificationIdFunction = workTaskTypeToClassificationIdFunction;
    }

    public void addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        Integer classification = getClassification(workProjectSeries);
        boolean stateChange = bandwidthClassificationWorkProjectSeriesMap.computeIfAbsent(classification, k -> new HashSet<>()).add(workProjectSeries);
        if (stateChange) {
            voidSnapshot();
            if (!workProjectSeries.getWorkTaskSeriesSetView().isEmpty()) {
                addCycleSubspanGroupToSeries(workProjectSeries);
            }
        } else {
            log.debug("Entry already present: snapshot preserved.");
        };
    }

    private void voidSnapshot() {
        currentSnapshot = null;
    }

    public void removeSeriesClassificationFromCache(WorkProjectSeries workProjectSeries) {
        voidSnapshot();
        cycleSubspanAllocationCache.remove(getClassification(workProjectSeries));
    }

    public void addCycleSubspanGroupToSeries(WorkProjectSeries workProjectSeries) {
        voidSnapshot();
        cycleSubspanAllocationCache.remove(getClassification(workProjectSeries));
    }

    protected Integer getClassification(@NotNull WorkProjectSeries workProjectSeries) {
        WorkTaskType workTaskType = workProjectSeries.getWorkTaskType();
        return getClassification(Math.toIntExact(workTaskType.getWorkTaskTypeIndex()));
    }

    protected Integer getClassification(Integer workTaskType) {
        return workTaskTypeToClassificationIdFunction.apply(workTaskType);
    }

    private void buildSnapshot() {
        // Start by making a fresh map
        Map<Integer, Map<CycleSubspan, Set<WorkProjectSeries>>> updatedAllocationCache = new HashMap<>();
        Set<Integer> existingSubjectCaches = cycleSubspanAllocationCache.keySet();

        // For the allocation caches that haven't been voided since the last snapshot, add them straight to the map.
        for (Integer classification : existingSubjectCaches) {
            updatedAllocationCache.put(classification, this.cycleSubspanAllocationCache.get(classification));
        }

        // Filter the WorkProjectSeries that don't belong to one of the preserved cache classifications.
        Set<WorkProjectSeries> cyclesNeedingUpdating = getWorkProjectSeriesSet().stream()
                .filter(workProjectSeries -> !existingSubjectCaches.contains(getClassification(workProjectSeries)))
                .collect(Collectors.toSet());

        // Add each CycleSubspan to the classification's inner map.
        for (WorkProjectSeries workProjectSeries : cyclesNeedingUpdating
        ) {
            for (CycleSubspan tPeriod : workProjectSeries.getCycleSubspanSetView()) {
                this.addCycleSubspanToCache(tPeriod, workProjectSeries, updatedAllocationCache);
            }
        }

        // Get the key set of all the classifications, which are now all up to date...
        Set<Integer> allClassificationsNowUpdated = new HashSet<>(updatedAllocationCache.keySet());
        // ... but remove the ones we didn't need to update ...
        allClassificationsNowUpdated.removeAll(existingSubjectCaches);
        // ... and then add them to the master cache for next time
        for (Integer updatedSubject : allClassificationsNowUpdated) {
            this.cycleSubspanAllocationCache.put(updatedSubject, updatedAllocationCache.get(updatedSubject));
        }

        // Create a new snapshot from the updated data, and store it for use by the dependencies.
        currentSnapshot = new WorkTaskTypeClassificationConcurrencySnapshot<>(
                new HashSet<>(getWorkProjectSeriesSet()),
                Collections.unmodifiableMap(bandwidthClassificationWorkProjectSeriesMap), // <- this gives us the workProjectSeries within a given classification
                new HashMap<>(updatedAllocationCache),
                // <- this gives us the classification for a given workTaskType
                workTaskTypeToClassificationIdFunction
        );
    }

    private void addCycleSubspanToCache(
            CycleSubspan cycleSubspan,
            WorkProjectSeries workProjectSeries,
            Map<Integer, Map<CycleSubspan, Set<WorkProjectSeries>>> allocationCache
    ) {
        Integer classification = getClassification(workProjectSeries);
        Map<CycleSubspan, Set<WorkProjectSeries>> classificationAllocationCache = allocationCache.computeIfAbsent(classification, k -> new HashMap<>());
        Set<WorkProjectSeries> allocatedSeriesAtThisCycleSubspan = classificationAllocationCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
        allocatedSeriesAtThisCycleSubspan.add(workProjectSeries);
    }

    public Set<WorkProjectSeries> getWorkProjectSeriesSet() {
        return new HashSet<>(bandwidthClassificationWorkProjectSeriesMap.values().stream().flatMap(Set::stream).toList());
    }


    public WorkTaskTypeConcurrencySnapshot<T> getCurrentSnapshot() {
        if (currentSnapshot == null) buildSnapshot();
        return currentSnapshot;
    }
}
