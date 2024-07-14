package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jgrapht.Graph;
import org.jgrapht.Graphs;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public class WorkTaskTypeClassificationConcurrencySnapshot<T extends LongIdentifiable> implements WorkTaskTypeConcurrencySnapshot<T> {
    private final Set<WorkProjectSeries> workProjectSeriesSnapshot;
    private final Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Set<WorkProjectSeries>> classificationSetMap;
    private final Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot;
    private final Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> workTaskTypeBandwidthClassificationMapMap = new HashMap<>();
    private final Function<WorkTaskType, Set<WorkProjectSeries>> workProjectSeriesSetFunction;
    private final ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> classificationGraph;
    private final BiMap<LinkedHashMap<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>>, CycleSubspanGroup, Double> traversalQueryCacheMap = new HashBiMap<>();

    public WorkTaskTypeClassificationConcurrencySnapshot(
            Set<WorkProjectSeries> workProjectSeriesSnapshot,
            Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Set<WorkProjectSeries>> classificationSetMap, Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot,
            Function<WorkTaskType, Set<WorkProjectSeries>> workProjectSeriesSetFunction,
            ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> classificationGraph) {
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.classificationSetMap = classificationSetMap;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
        this.workProjectSeriesSetFunction = workProjectSeriesSetFunction;
        this.classificationGraph = classificationGraph;
    }

    @Override
    public Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup) {
        return Set.of();
    }

    @Override
    public ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getBandwidthClassificationGraph() {
        return classificationGraph;
    }

    @Override
    public Double compareComponentTraversal(LinkedHashMap<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>> concurrencyDeltaAndLimitMap, CycleSubspanGroup cycleSubspanGroup) {
        if (concurrencyDeltaAndLimitMap.isEmpty()) return Double.POSITIVE_INFINITY; // TODO added a log to indicate this happened.
        if (traversalQueryCacheMap.containsKey(concurrencyDeltaAndLimitMap, cycleSubspanGroup)) return traversalQueryCacheMap.get(concurrencyDeltaAndLimitMap, cycleSubspanGroup);

        Double currentConcurrency = 0D;
        Integer currentLimit = 0;
        for (Map.Entry<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>> setListEntry : concurrencyDeltaAndLimitMap.entrySet()) {
            Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> classificationSet = setListEntry.getKey();
            List<Integer> deltaAndLimit = setListEntry.getValue();
            currentLimit = deltaAndLimit.get(1);
            for (Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> classification : classificationSet) {
                Integer sumConcurrencyThisClassification = Optional.ofNullable(workTaskTypeBandwidthClassificationMapMap.get(classification))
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
        return workProjectSeriesSetFunction.apply(workTaskType);
    }

    public boolean contains(WorkProjectSeries workProjectSeries) {
        return workProjectSeriesSnapshot.contains(workProjectSeries);
    }

    public Set<WorkProjectSeries> getCycleOverlaps(Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> subject, CycleSubspanGroup cycleSubSpanGroup) {
    Map<CycleSubspanGroup, Set<WorkProjectSeries>> subjectSpecificLessonTimeOverlaps = workTaskTypeBandwidthClassificationMapMap.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(subject, cycleSubSpanGroup));
    }

    private Set<WorkProjectSeries> buildNewOverlapCache(Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> subject, CycleSubspanGroup cycleSubSpanGroup) {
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
