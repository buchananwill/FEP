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

import java.util.*;
import java.util.stream.Collectors;

public class BandwidthClassificationGraphManager<T extends LongIdentifiable>  {

    private final Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Set<WorkProjectSeries>> bandwidthClassificationWorkProjectSeriesMap = new HashMap<>();
    private final Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> cycleSubspanAllocationCache = new HashMap<>();
    private final ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> workTaskTypeClassificationGraph;
    private WorkTaskTypeConcurrencySnapshot<T> currentSnapshot = null;

    public BandwidthClassificationGraphManager(ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> workTaskTypeClassificationGraph) {
        this.workTaskTypeClassificationGraph = workTaskTypeClassificationGraph;
    }

    public ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getWorkTaskTypeClassificationGraph() {
        return workTaskTypeClassificationGraph;
    }

    public void addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> classification = getClassification(workProjectSeries);
        boolean stateChange = bandwidthClassificationWorkProjectSeriesMap.computeIfAbsent(classification, k -> new HashSet<>()).add(workProjectSeries);
        if (stateChange) {
            currentSnapshot = null;
        };
    }

    public void removeSeriesClassificationFromCache(WorkProjectSeries workProjectSeries) {
            currentSnapshot = null;
            cycleSubspanAllocationCache.remove(getClassification(workProjectSeries));
    }

    public void addCycleSubspanGroupToSeries(WorkProjectSeries workProjectSeries) {
            currentSnapshot = null;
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
        Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> updatedAllocationCache = new HashMap<>();
        Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> existingSubjectCaches = cycleSubspanAllocationCache.keySet();
        for (Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> classification : existingSubjectCaches) {
            updatedAllocationCache.put(classification, this.cycleSubspanAllocationCache.get(classification));
        }
        Set<WorkProjectSeries> cyclesNeedingUpdating = getWorkProjectSeriesSet().stream()
                .filter(workProjectSeries -> !existingSubjectCaches.contains(getClassification(workProjectSeries)))
                .collect(Collectors.toSet());

        for (WorkProjectSeries workProjectSeries : cyclesNeedingUpdating
        ) {
            for (CycleSubspan tPeriod : workProjectSeries.getCycleSubspanSetView()) {
                this.addCycleSubspanToCache(tPeriod, workProjectSeries, updatedAllocationCache);
            }
        }
        Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> updatedSubjects = new HashSet<>(updatedAllocationCache.keySet());
        updatedSubjects.removeAll(existingSubjectCaches);
        for (Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> updatedSubject : updatedSubjects) {
            this.cycleSubspanAllocationCache.put(updatedSubject, updatedAllocationCache.get(updatedSubject));
        }

        currentSnapshot = new WorkTaskTypeClassificationConcurrencySnapshot<>(
                new HashSet<>(getWorkProjectSeriesSet()),
                Collections.unmodifiableMap(bandwidthClassificationWorkProjectSeriesMap), // <- this gives us the workProjectSeries within a given classification
                new HashMap<>(updatedAllocationCache),
                workTaskType -> bandwidthClassificationWorkProjectSeriesMap.get(getClassification(workTaskType)), // <- this gives us the classification for a given workTaskType
                workTaskTypeClassificationGraph
        );
    }

    private void addCycleSubspanToCache(CycleSubspan cycleSubspan, WorkProjectSeries workProjectSeries, Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> allocationCache) {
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
