package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;

public class WorkTaskTypeClassificationConcurrencySnapshot<T extends LongIdentifiable> implements WorkTaskTypeConcurrencySnapshot<T> {
    private final Set<WorkProjectSeries> workProjectSeriesSnapshot;
    private final Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Set<WorkProjectSeries>> classificationSetMap;
    private final Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> classificationAllocationCacheMap;
    private final Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> workTaskTypeBandwidthClassificationMapMap = new HashMap<>();
    private final Function<WorkTaskType, Set<WorkProjectSeries>> workProjectSeriesSetFunction;
    private final ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> classificationGraph;
    private final BiFunction<T, Set<WorkTaskTypeResourceRequirement>, Integer> tCapacityFunction;
    private final BiMap<LinkedHashMap<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>>, CycleSubspanGroup, Double> traversalQueryCacheMap = new HashBiMap<>();

    public WorkTaskTypeClassificationConcurrencySnapshot(
            Set<WorkProjectSeries> workProjectSeriesSnapshot,
            Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Set<WorkProjectSeries>> classificationSetMap,
            ClassificationCacheMap<T> classificationAllocationCacheMap,
            Function<WorkTaskType, Set<WorkProjectSeries>> workProjectSeriesSetFunction,
            ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> classificationGraph,
            BiFunction<T, Set<WorkTaskTypeResourceRequirement>, Integer> tCapacityFunction
    ) {
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.classificationSetMap = classificationSetMap;
        this.classificationAllocationCacheMap = classificationAllocationCacheMap;
        this.workProjectSeriesSetFunction = workProjectSeriesSetFunction;
        this.classificationGraph = classificationGraph;
        this.tCapacityFunction = tCapacityFunction;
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
                Integer sumConcurrencyThisClassification = Optional.ofNullable(classificationAllocationCacheMap.get(classification))
                        .map(innerMap -> cycleSubspanGroup.getCycleSubSpans().stream().map(cycleSubspan -> innerMap.getOrDefault(cycleSubspan, new HashSet<>())).toList()) // Supplying a default empty hashset to avoid null pointer in the next mapping.
                        .map(ifNotNullWorkProjectSeriesListForEachCycleSubspan -> ifNotNullWorkProjectSeriesListForEachCycleSubspan
                                .stream()
                                .map(setOfWorkProjectSeriesToSum -> setOfWorkProjectSeriesToSum.stream()
                                        .map(WorkProjectSeries::getWorkProjectSeriesSchema)
                                        .map(WorkProjectSeriesSchema::getWorkProjectBandwidth)
                                        .reduce(Integer::sum)
                                        .orElse(0))
                                .max(Integer::compareTo) // we only need to know the max concurrency across any CycleSubspan within this group.
                                .orElse(0)) // Use 0 as a default value.
                        .orElse(0); // Use zero again if the classification wasn't present in the allocationCacheMap at all.
                currentConcurrency += sumConcurrencyThisClassification;
            }
            if ((deltaAndLimit.get(0) + currentConcurrency) > currentLimit) return Double.POSITIVE_INFINITY;
        }

        double residual = currentLimit - currentConcurrency;
        traversalQueryCacheMap.put(concurrencyDeltaAndLimitMap, cycleSubspanGroup, residual);
        return residual;
    }

    @Override
    public Comparator<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> getWorkTaskTypeClassificationComparator() {
        return Comparator.comparing(workTaskTypeTSetClassification -> {
            Set<WorkProjectSeries> workProjectSeriesSet = classificationSetMap.get(workTaskTypeTSetClassification);
            Integer taskVolume = workProjectSeriesSet.stream()
                    .map(workProjectSeries -> workProjectSeries.getWorkProjectSeriesSchema().getDeliveryAllocationsPerCycle())
                    .reduce(Integer::sum)
                    .orElse(0);
            Integer capacity = workTaskTypeTSetClassification.getSetOfU().stream()
                    .map(t -> tCapacityFunction.apply(t, workTaskTypeTSetClassification.getClassificationReference()))
                    .reduce(Integer::sum)
                    .orElse(0);
            return capacity-taskVolume;
        });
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
        Map<CycleSubspan, Set<WorkProjectSeries>> subjectExclusionCache = classificationAllocationCacheMap.computeIfAbsent(subject, k -> new HashMap<>());
        Set<CycleSubspan> cycleSubSpans = cycleSubSpanGroup.getCycleSubSpans();
        Set<WorkProjectSeries> set = new HashSet<>();
        for (CycleSubspan cycleSubspan : cycleSubSpans) {
            Set<WorkProjectSeries> workProjectSeries = subjectExclusionCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
            set.addAll(workProjectSeries);
        }
        return set;
    }

}
