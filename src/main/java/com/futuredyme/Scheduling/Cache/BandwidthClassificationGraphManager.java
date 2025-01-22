package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BandwidthClassificationGraphManager<T extends LongIdentifiable>  {

    private static final Logger log = LoggerFactory.getLogger(BandwidthClassificationGraphManager.class);
    private final Map<Integer, Set<WorkProjectFactory>> bandwidthClassificationWorkProjectMap = new HashMap<>();
    private final Map<Integer, Map<Integer, Set<WorkProjectFactory>>> classificationIndexToCyclesSubspanIndexAllocationMap = new HashMap<>();
    private WorkTypeConcurrencySnapshot<T> currentSnapshot = null;
    private final Function<Integer, Integer> workTypeToClassificationIndexFunction;

    public BandwidthClassificationGraphManager(Function<Integer, Integer> workTypeToClassificationIndexFunction) {
        this.workTypeToClassificationIndexFunction = workTypeToClassificationIndexFunction;
    }

    public void addEntry(@NotNull WorkProjectFactory workProject) {
        Integer classification = getClassification(workProject);
        boolean stateChange = bandwidthClassificationWorkProjectMap.computeIfAbsent(classification, k -> new HashSet<>()).add(workProject);
        if (stateChange) {
            voidSnapshot();
            if (!workProject.getAllocationSet().isEmpty()) {
                addCycleSubspanGroupToSeries(workProject);
            }
        } else {
            log.debug("Entry already present: snapshot preserved.");
        };
    }

    private void voidSnapshot() {
        currentSnapshot = null;
    }

    public void removeSeriesClassificationFromCache(WorkProjectFactory workProject) {
        voidSnapshot();
        classificationIndexToCyclesSubspanIndexAllocationMap.remove(getClassification(workProject));
    }

    public void addCycleSubspanGroupToSeries(WorkProjectFactory workProject) {
        voidSnapshot();
        classificationIndexToCyclesSubspanIndexAllocationMap.remove(getClassification(workProject));
    }

    protected Integer getClassification(@NotNull WorkProjectFactory workProjectFactory) {
        int workTypeIndex = workProjectFactory.getWorkTypeZeroIndex();
        return getClassification(workTypeIndex);
    }

    protected Integer getClassification(Integer workTypeIndex) {
        return workTypeToClassificationIndexFunction.apply(workTypeIndex);
    }

    private void buildSnapshot() {
        // Start by making a fresh map
        Map<Integer, Map<Integer, Set<WorkProjectFactory>>> updatedAllocationCache = new HashMap<>();
        Set<Integer> existingSubjectCaches = classificationIndexToCyclesSubspanIndexAllocationMap.keySet();

        // For the allocation caches that haven't been voided since the last snapshot, add them straight to the map.
        for (Integer classification : existingSubjectCaches) {
            updatedAllocationCache.put(classification, this.classificationIndexToCyclesSubspanIndexAllocationMap.get(classification));
        }

        // Filter the WorkProject that don't belong to one of the preserved cache classifications.
        Set<WorkProjectFactory> cyclesNeedingUpdating = getWorkProjectSet().stream()
                .filter(workProject -> !existingSubjectCaches.contains(getClassification(workProject)))
                .collect(Collectors.toSet());

        // Add each CycleSubspan to the classification's inner map.
        for (WorkProjectFactory workProjectFactory : cyclesNeedingUpdating
        ) {
            // TODO: Optimize this line by using the BitSets.
            for (Integer tPeriod : workProjectFactory.getCycleSubspanIndexAllocationSet()) {
                this.addCycleSubspanToCache(tPeriod, workProjectFactory, updatedAllocationCache);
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
        currentSnapshot = new WorkTypeClassificationConcurrencySnapshot<>(
                new HashSet<>(getWorkProjectSet()),
                Collections.unmodifiableMap(bandwidthClassificationWorkProjectMap), // <- this gives us the workProject within a given classification
                new HashMap<>(updatedAllocationCache),
                workTypeToClassificationIndexFunction // <- this gives us the classification for a given workType
        );
    }

    private void addCycleSubspanToCache(
            Integer cycleSubspanIndex,
            WorkProjectFactory workProjectFactory,
            Map<Integer, Map<Integer, Set<WorkProjectFactory>>> allocationCache
    ) {
        Integer classification = getClassification(workProjectFactory);
        Map<Integer, Set<WorkProjectFactory>> classificationAllocationCache = allocationCache.computeIfAbsent(classification, k -> new HashMap<>());
        Set<WorkProjectFactory> allocatedSeriesAtThisCycleSubspan = classificationAllocationCache.computeIfAbsent(cycleSubspanIndex, k -> new HashSet<>());
        allocatedSeriesAtThisCycleSubspan.add(workProjectFactory);
    }

    public Set<WorkProjectFactory> getWorkProjectSet() {
        return new HashSet<>(bandwidthClassificationWorkProjectMap.values().stream().flatMap(Set::stream).toList());
    }


    public WorkTypeConcurrencySnapshot<T> getCurrentSnapshot() {
        if (currentSnapshot == null) buildSnapshot();
        return currentSnapshot;
    }
}
