package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;
import java.util.stream.Collectors;

public class WorkTaskTypeGraphBasedCache implements SchedulingWorkProjectSeriesCache {

    private final Map<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Set<WorkProjectSeries>> bandwidthClassificationWorkProjectSeriesMap = new HashMap<>();

    private final Map<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> cycleSubspanAllocationCache = new HashMap<>();
    private final ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> workTaskTypeClassificationGraph;
    private WorkTaskTypeConcurrencySnapshot currentSnapshot = null;

    public WorkTaskTypeGraphBasedCache(ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> workTaskTypeClassificationGraph) {
        this.workTaskTypeClassificationGraph = workTaskTypeClassificationGraph;

    }

    public ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getWorkTaskTypeClassificationGraph() {
        return workTaskTypeClassificationGraph;
    }

    @Override
    public void addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> classification = getClassification(workProjectSeries);
        boolean stateChange = bandwidthClassificationWorkProjectSeriesMap.computeIfAbsent(classification, k -> new HashSet<>()).add(workProjectSeries);
        if (stateChange) {
            currentSnapshot = null;
        };
    }

    protected Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> getClassification(@NotNull WorkProjectSeries workProjectSeries) {
        WorkTaskType workTaskType = workProjectSeries.getWorkTaskType();
        return getClassification(workTaskType);
    }

    protected Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> getClassification(WorkTaskType workTaskType) {
        return workTaskTypeClassificationGraph.getClassificationA(workTaskType);
    }

    @Override
    public void removeCycleSubspanGroupFromSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.removeWorkTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            cycleSubspanAllocationCache.remove(getClassification(workProjectSeries));
        }
    }

    @Override
    public boolean addCycleSubspanGroupToSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.addTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            cycleSubspanAllocationCache.remove(getClassification(workProjectSeries));
        }
        return stateChange;
    }

    @Override
    public Set<WorkProjectSeries> getWorkProjectSeriesSet() {
        return new HashSet<>(bandwidthClassificationWorkProjectSeriesMap.values().stream().flatMap(Set::stream).toList());
    }

    @Override
    public WorkTaskTypeConcurrencySnapshot getSnapshot() {
        if (currentSnapshot==null) {
            buildSnapshot();
        }

        return currentSnapshot;
    }

    private void buildSnapshot() {
        Map<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> updatedExclusionCache = new HashMap<>();
        Set<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> existingSubjectCaches = cycleSubspanAllocationCache.keySet();
        for (Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> classification : existingSubjectCaches) {
            updatedExclusionCache.put(classification, this.cycleSubspanAllocationCache.get(classification));
        }
        Set<WorkProjectSeries> cyclesNeedingUpdating = getWorkProjectSeriesSet().stream()
                .filter(workProjectSeries -> !existingSubjectCaches.contains(getClassification(workProjectSeries)))
                .collect(Collectors.toSet());

        for (WorkProjectSeries workProjectSeries : cyclesNeedingUpdating
        ) {
            workProjectSeries.getCycleSubspanSetView().forEach(tPeriod -> this.addCycleSubspanToCache(tPeriod, workProjectSeries, updatedExclusionCache));
        }
        Set<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> updatedSubjects = new HashSet<>(updatedExclusionCache.keySet());
        updatedSubjects.removeAll(existingSubjectCaches);
        for (Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> updatedSubject : updatedSubjects) {
            this.cycleSubspanAllocationCache.put(updatedSubject, updatedExclusionCache.get(updatedSubject));
        }

        currentSnapshot = new WorkTaskTypeClassificationConcurrencySnapshot(
                new HashSet<>(getWorkProjectSeriesSet()),
                Collections.unmodifiableMap(bandwidthClassificationWorkProjectSeriesMap), new HashMap<>(updatedExclusionCache),
                this
        );
    }

    private void addCycleSubspanToCache(CycleSubspan cycleSubspan, WorkProjectSeries workProjectSeries, Map<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCache) {
        Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> classification = getClassification(workProjectSeries);
        Map<CycleSubspan, Set<WorkProjectSeries>> classificationExclusionCache = exclusionCache.computeIfAbsent(classification, k -> new HashMap<>());
        Set<WorkProjectSeries> excludedSeries = classificationExclusionCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
        excludedSeries.add(workProjectSeries);
    }



    @Override
    public Set<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> getAllClassifications() {
        return workTaskTypeClassificationGraph.getAllTypeAReferences();
    }
}
