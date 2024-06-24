package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WorkTaskTypeGraphBasedCache implements SchedulingWorkProjectSeriesCache {

    private final Map<WorkTaskTypeBandwidthClassification, Set<WorkProjectSeries>> bandwidthClassificationWorkProjectSeriesMap = new HashMap<>();

    private final Map<WorkTaskTypeBandwidthClassification, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCache = new HashMap<>();

    public WorkTaskTypeClassificationGraph getWorkTaskTypeClassificationGraph() {
        return workTaskTypeClassificationGraph;
    }

    private final WorkTaskTypeClassificationGraph workTaskTypeClassificationGraph;

    private WorkTaskTypeConcurrencySnapshot currentSnapshot = null;

    public WorkTaskTypeGraphBasedCache(WorkTaskTypeClassificationGraph workTaskTypeClassificationGraph) {
        this.workTaskTypeClassificationGraph = workTaskTypeClassificationGraph;

    }

    @Override
    public void addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        WorkTaskTypeBandwidthClassification classification = getClassification(workProjectSeries);
        boolean stateChange = bandwidthClassificationWorkProjectSeriesMap.computeIfAbsent(classification, k -> new HashSet<>()).add(workProjectSeries);
        if (stateChange) {
            currentSnapshot = null;
        };
    }

    protected WorkTaskTypeBandwidthClassification getClassification(@NotNull WorkProjectSeries workProjectSeries) {
        WorkTaskType workTaskType = workProjectSeries.getWorkTaskType();
        return getClassification(workTaskType);
    }

    protected WorkTaskTypeBandwidthClassification getClassification(WorkTaskType workTaskType) {
        return workTaskTypeClassificationGraph.getClassification(workTaskType);
    }

    @Override
    public void removeCycleSubspanGroupFromSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.removeWorkTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            WorkTaskTypeBandwidthClassification classification = workTaskTypeClassificationGraph.getClassification(workProjectSeries.getWorkTaskType());
            exclusionCache.remove(classification);
        }
    }

    @Override
    public boolean addCycleSubspanGroupToSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.addTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            exclusionCache.remove(getClassification(workProjectSeries));
        }
        return stateChange;
    }

    @Override
    public Stream<WorkProjectSeries> stream(){
        return getWorkProjectSeriesSet().stream();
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
        Map<WorkTaskTypeBandwidthClassification, Map<CycleSubspan, Set<WorkProjectSeries>>> updatedExclusionCache = new HashMap<>();
        Set<WorkTaskTypeBandwidthClassification> existingSubjectCaches = exclusionCache.keySet();
        for (WorkTaskTypeBandwidthClassification classification : existingSubjectCaches) {
            updatedExclusionCache.put(classification, this.exclusionCache.get(classification));
        }
        Set<WorkProjectSeries> cyclesNeedingUpdating = getWorkProjectSeriesSet().stream()
                .filter(workProjectSeries -> !existingSubjectCaches.contains(getClassification(workProjectSeries)))
                .collect(Collectors.toSet());

        for (WorkProjectSeries workProjectSeries : cyclesNeedingUpdating
        ) {
            workProjectSeries.stream().forEach(tPeriod -> this.addCycleSubspanToCache(tPeriod, workProjectSeries, updatedExclusionCache));
        }
        Set<WorkTaskTypeBandwidthClassification> updatedSubjects = new HashSet<>(updatedExclusionCache.keySet());
        updatedSubjects.removeAll(existingSubjectCaches);
        for (WorkTaskTypeBandwidthClassification updatedSubject : updatedSubjects) {
            this.exclusionCache.put(updatedSubject, updatedExclusionCache.get(updatedSubject));
        }

        currentSnapshot = new WorkTaskTypeClassificationConcurrencySnapshot(
                new HashSet<>(getWorkProjectSeriesSet()),
                Collections.unmodifiableMap(bandwidthClassificationWorkProjectSeriesMap), new HashMap<>(updatedExclusionCache),
                this
        );
    }

    private void addCycleSubspanToCache(CycleSubspan cycleSubspan, WorkProjectSeries workProjectSeries, Map<WorkTaskTypeBandwidthClassification, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCache) {
        WorkTaskTypeBandwidthClassification classification = getClassification(workProjectSeries);
        Map<CycleSubspan, Set<WorkProjectSeries>> classificationExclusionCache = exclusionCache.computeIfAbsent(classification, k -> new HashMap<>());
        Set<WorkProjectSeries> excludedSeries = classificationExclusionCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
        excludedSeries.add(workProjectSeries);
    }



    @Override
    public Set<WorkTaskTypeBandwidthClassification> getAllClassifications() {
        return workTaskTypeClassificationGraph.getAllTypeAReferences();
    }
}
