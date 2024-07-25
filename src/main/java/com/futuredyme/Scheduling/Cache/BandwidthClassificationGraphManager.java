package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BandwidthClassificationGraphManager<T extends LongIdentifiable>  {

    private static final Logger log = LoggerFactory.getLogger(BandwidthClassificationGraphManager.class);
    private final Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Set<WorkProjectSeries>> bandwidthClassificationWorkProjectSeriesMap = new HashMap<>();
    private final ClassificationCacheMap<T> cycleSubspanAllocationCache = new ClassificationCacheHashMap<>();
    private final ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> workTaskTypeClassificationGraph;
    private WorkTaskTypeConcurrencySnapshot<T> currentSnapshot = null;
    private final BiFunction<T, Set<WorkTaskTypeResourceRequirement>, Integer> capacityTFunction;

    public BandwidthClassificationGraphManager(ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> workTaskTypeClassificationGraph, BiFunction<T, Set<WorkTaskTypeResourceRequirement>, Integer> capacityTFunction) {
        this.workTaskTypeClassificationGraph = workTaskTypeClassificationGraph;
        this.capacityTFunction = capacityTFunction;
    }

    public ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getWorkTaskTypeClassificationGraph() {
        return workTaskTypeClassificationGraph;
    }

    public void addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> classification = getClassification(workProjectSeries);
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

    protected Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> getClassification(@NotNull WorkProjectSeries workProjectSeries) {
        WorkTaskType workTaskType = workProjectSeries.getWorkTaskType();
        return getClassification(workTaskType);
    }

    protected Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> getClassification(WorkTaskType workTaskType) {
        return workTaskTypeClassificationGraph.getClassificationA(workTaskType);
    }

    private void buildSnapshot() {
        // Start by making a fresh map
        ClassificationCacheMap<T> updatedAllocationCache = new ClassificationCacheHashMap<>();
        Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> existingSubjectCaches = cycleSubspanAllocationCache.keySet();

        // For the allocation caches that haven't been voided since the last snapshot, add them straight to the map.
        for (Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> classification : existingSubjectCaches) {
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
        Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> allClassificationsNowUpdated = new HashSet<>(updatedAllocationCache.keySet());
        // ... but remove the ones we didn't need to update ...
        allClassificationsNowUpdated.removeAll(existingSubjectCaches);
        // ... and then add them to the master cache for next time
        for (Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> updatedSubject : allClassificationsNowUpdated) {
            this.cycleSubspanAllocationCache.put(updatedSubject, updatedAllocationCache.get(updatedSubject));
        }

        // Create a new snapshot from the updated data, and store it for use by the dependencies.
        currentSnapshot = new WorkTaskTypeClassificationConcurrencySnapshot<>(
                new HashSet<>(getWorkProjectSeriesSet()),
                Collections.unmodifiableMap(bandwidthClassificationWorkProjectSeriesMap), // <- this gives us the workProjectSeries within a given classification
                new ClassificationCacheHashMap<>(updatedAllocationCache),
                workTaskType -> bandwidthClassificationWorkProjectSeriesMap.get(getClassification(workTaskType)), // <- this gives us the classification for a given workTaskType
                workTaskTypeClassificationGraph,
                this.capacityTFunction
        );
    }

    private void addCycleSubspanToCache(
            CycleSubspan cycleSubspan,
            WorkProjectSeries workProjectSeries,
            ClassificationCacheMap<T> allocationCache
    ) {
        Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> classification = getClassification(workProjectSeries);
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
