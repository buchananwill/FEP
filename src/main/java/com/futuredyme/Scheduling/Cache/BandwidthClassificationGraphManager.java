package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BandwidthClassificationGraphManager<T extends LongIdentifiable>  {

    private static final Logger log = LoggerFactory.getLogger(BandwidthClassificationGraphManager.class);
    private final Map<Integer, Set<WorkProjectSeriesFactory>> bandwidthClassificationWorkProjectSeriesMap = new HashMap<>();
    private final Map<Integer, Map<Integer, Set<WorkProjectSeriesFactory>>> classificationIndexToCyclesSubspanIndexAllocationMap = new HashMap<>();
    private WorkTaskTypeConcurrencySnapshot<T> currentSnapshot = null;
    private final Function<Integer, Integer> workTaskTypeToClassificationIdFunction;

    public BandwidthClassificationGraphManager(Function<Integer, Integer> workTaskTypeToClassificationIdFunction) {
        this.workTaskTypeToClassificationIdFunction = workTaskTypeToClassificationIdFunction;
    }

    public void addEntry(@NotNull WorkProjectSeriesFactory workProjectSeries) {
        Integer classification = getClassification(workProjectSeries);
        boolean stateChange = bandwidthClassificationWorkProjectSeriesMap.computeIfAbsent(classification, k -> new HashSet<>()).add(workProjectSeries);
        if (stateChange) {
            voidSnapshot();
            if (!workProjectSeries.getAllocationSet().isEmpty()) {
                addCycleSubspanGroupToSeries(workProjectSeries);
            }
        } else {
            log.debug("Entry already present: snapshot preserved.");
        };
    }

    private void voidSnapshot() {
        currentSnapshot = null;
    }

    public void removeSeriesClassificationFromCache(WorkProjectSeriesFactory workProjectSeries) {
        voidSnapshot();
        classificationIndexToCyclesSubspanIndexAllocationMap.remove(getClassification(workProjectSeries));
    }

    public void addCycleSubspanGroupToSeries(WorkProjectSeriesFactory workProjectSeries) {
        voidSnapshot();
        classificationIndexToCyclesSubspanIndexAllocationMap.remove(getClassification(workProjectSeries));
    }

    protected Integer getClassification(@NotNull WorkProjectSeriesFactory workProjectSeries) {
        int workTaskTypeIndex = workProjectSeries.getWorkTaskTypeZeroIndex();
        return getClassification(workTaskTypeIndex);
    }

    protected Integer getClassification(Integer workTaskTypeIndex) {
        return workTaskTypeToClassificationIdFunction.apply(workTaskTypeIndex);
    }

    private void buildSnapshot() {
        // Start by making a fresh map
        Map<Integer, Map<Integer, Set<WorkProjectSeriesFactory>>> updatedAllocationCache = new HashMap<>();
        Set<Integer> existingSubjectCaches = classificationIndexToCyclesSubspanIndexAllocationMap.keySet();

        // For the allocation caches that haven't been voided since the last snapshot, add them straight to the map.
        for (Integer classification : existingSubjectCaches) {
            updatedAllocationCache.put(classification, this.classificationIndexToCyclesSubspanIndexAllocationMap.get(classification));
        }

        // Filter the WorkProjectSeries that don't belong to one of the preserved cache classifications.
        Set<WorkProjectSeriesFactory> cyclesNeedingUpdating = getWorkProjectSeriesSet().stream()
                .filter(workProjectSeries -> !existingSubjectCaches.contains(getClassification(workProjectSeries)))
                .collect(Collectors.toSet());

        // Add each CycleSubspan to the classification's inner map.
        for (WorkProjectSeriesFactory workProjectSeriesFactory : cyclesNeedingUpdating
        ) {
            // TODO: Optimize this line by using the BitSets.
            for (Integer tPeriod : workProjectSeriesFactory.getCycleSubspanIndexAllocationSet()) {
                this.addCycleSubspanToCache(tPeriod, workProjectSeriesFactory, updatedAllocationCache);
            }
        }

        // Get the key set of all the classifications, which are now all up to date...
        Set<Integer> allClassificationsNowUpdated = new HashSet<>(updatedAllocationCache.keySet());
        // ... but remove the ones we didn't need to update ...
        allClassificationsNowUpdated.removeAll(existingSubjectCaches);
        // ... and then add them to the master cache for next time
        for (Integer updatedSubject : allClassificationsNowUpdated) {
            this.classificationIndexToCyclesSubspanIndexAllocationMap.put(updatedSubject, updatedAllocationCache.get(updatedSubject));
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
            Integer cycleSubspanIndex,
            WorkProjectSeriesFactory workProjectSeriesFactory,
            Map<Integer, Map<Integer, Set<WorkProjectSeriesFactory>>> allocationCache
    ) {
        Integer classification = getClassification(workProjectSeriesFactory);
        Map<Integer, Set<WorkProjectSeriesFactory>> classificationAllocationCache = allocationCache.computeIfAbsent(classification, k -> new HashMap<>());
        Set<WorkProjectSeriesFactory> allocatedSeriesAtThisCycleSubspan = classificationAllocationCache.computeIfAbsent(cycleSubspanIndex, k -> new HashSet<>());
        allocatedSeriesAtThisCycleSubspan.add(workProjectSeriesFactory);
    }

    public Set<WorkProjectSeriesFactory> getWorkProjectSeriesSet() {
        return new HashSet<>(bandwidthClassificationWorkProjectSeriesMap.values().stream().flatMap(Set::stream).toList());
    }


    public WorkTaskTypeConcurrencySnapshot<T> getCurrentSnapshot() {
        if (currentSnapshot == null) buildSnapshot();
        return currentSnapshot;
    }
}
