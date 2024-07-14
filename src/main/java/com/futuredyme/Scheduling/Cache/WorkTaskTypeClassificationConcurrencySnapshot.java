package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.BandwidthClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;

public class WorkTaskTypeClassificationConcurrencySnapshot implements WorkTaskTypeConcurrencySnapshot {
    private final Set<WorkProjectSeries> workProjectSeriesSnapshot;
    private final Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Set<WorkProjectSeries>> classificationSetMap;
    private final Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot;
    private final Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> workTaskTypeBandwidthClassificationMapHashMap = new HashMap<>();
    private final WorkTaskTypeGraphBasedCache workTaskTypeGraphBasedCache;
    private final BiMap<LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>>, CycleSubspanGroup, Double> traversalQueryCacheMap = new HashBiMap<>();

    public WorkTaskTypeClassificationConcurrencySnapshot(
            Set<WorkProjectSeries> workProjectSeriesSnapshot,
            Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Set<WorkProjectSeries>> classificationSetMap, HashMap<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot,
            WorkTaskTypeGraphBasedCache workTaskTypeGraphBasedCache
    ) {
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.classificationSetMap = classificationSetMap;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
        this.workTaskTypeGraphBasedCache = workTaskTypeGraphBasedCache;
    }

    @Override
    public Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup) {
        return Set.of();
    }

    @Override
    public Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> getAllClassifications() {
        return workTaskTypeGraphBasedCache.getAllClassifications();
    }

    @Override
    public BandwidthClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getBandwidthClassificationGraph() {
        return this.workTaskTypeGraphBasedCache.getWorkTaskTypeClassificationGraph();
    }

    @Override
    public Double compareComponentTraversal(LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>> concurrencyDeltaAndLimitMap, CycleSubspanGroup cycleSubspanGroup) {
        if (concurrencyDeltaAndLimitMap.isEmpty()) return Double.POSITIVE_INFINITY; // TODO added a log to indicate this happened.
        if (traversalQueryCacheMap.containsKey(concurrencyDeltaAndLimitMap, cycleSubspanGroup)) return traversalQueryCacheMap.get(concurrencyDeltaAndLimitMap, cycleSubspanGroup);

        Double currentConcurrency = 0D;
        Integer currentLimit = 0;
        for (Map.Entry<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>> setListEntry : concurrencyDeltaAndLimitMap.entrySet()) {
            Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> classificationSet = setListEntry.getKey();
            List<Integer> deltaAndLimit = setListEntry.getValue();
            currentLimit = deltaAndLimit.get(1);
            for (BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> classification : classificationSet) {
                Integer sumConcurrencyThisClassification = Optional.ofNullable(workTaskTypeBandwidthClassificationMapHashMap.get(classification))
                        .map(innerMap -> innerMap.get(cycleSubspanGroup))
                        .map(Set::stream)
                        .map(workProjectSeriesStream -> workProjectSeriesStream
                                .map(WorkProjectSeries::getWorkProjectSeriesSchema)
                                .map(WorkProjectSeriesSchema::getWorkProjectBandwidth)
                                .reduce(Integer::sum)
                                .orElse(0))
                        .orElse(0);
                currentConcurrency += sumConcurrencyThisClassification;
            }
            if ((deltaAndLimit.get(0) + currentConcurrency) > currentLimit) return Double.POSITIVE_INFINITY;
        }

        double residual = currentLimit - currentConcurrency;
        traversalQueryCacheMap.put(concurrencyDeltaAndLimitMap, cycleSubspanGroup, residual);
        return residual;
    }

    private Set<WorkProjectSeries> getWorkProjectSeriesSet(WorkTaskType workTaskType) {
        return classificationSetMap.get(workTaskTypeGraphBasedCache.getClassification(workTaskType));
    }

    public boolean contains(WorkProjectSeries workProjectSeries) {
        return workProjectSeriesSnapshot.contains(workProjectSeries);
    }

    public Set<WorkProjectSeries> getCycleOverlaps(BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> subject, CycleSubspanGroup cycleSubSpanGroup) {
    Map<CycleSubspanGroup, Set<WorkProjectSeries>> subjectSpecificLessonTimeOverlaps = workTaskTypeBandwidthClassificationMapHashMap.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(subject, cycleSubSpanGroup));
    }

    private Set<WorkProjectSeries> buildNewOverlapCache(BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> subject, CycleSubspanGroup cycleSubSpanGroup) {
        Map<CycleSubspan, Set<WorkProjectSeries>> subjectExclusionCache = exclusionCacheSnapshot.computeIfAbsent(subject, k -> new HashMap<>());
        Set<CycleSubspan> cycleSubSpans = cycleSubSpanGroup.getCycleSubSpans();
        Set<WorkProjectSeries> set = new HashSet<>();
        for (CycleSubspan cycleSubspan : cycleSubSpans) {
            Set<WorkProjectSeries> workProjectSeries = subjectExclusionCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
            set.addAll(workProjectSeries);
        }
        return set;
    }

}
