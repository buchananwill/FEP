package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public class WorkTaskTypeClassificationConcurrencySnapshot<T extends LongIdentifiable> implements WorkTaskTypeConcurrencySnapshot<T> {

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeClassificationConcurrencySnapshot.class);

    private final Set<WorkProjectSeries> workProjectSeriesSnapshot;
    private final Map<Classification<WorkTaskType, T, Set<ResourceRequirementItem>>, Set<WorkProjectSeries>> classificationSetMap;
    private final Map<Classification<WorkTaskType, T, Set<ResourceRequirementItem>>, Map<CycleSubspan, Set<WorkProjectSeries>>> classificationAllocationCacheMap;
    private final Map<Classification<WorkTaskType, T, Set<ResourceRequirementItem>>, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> workTaskTypeBandwidthClassificationMapMap = new HashMap<>();
    private final Function<WorkTaskType, Set<WorkProjectSeries>> workProjectSeriesSetFunction;
    private final ClassificationGraph<WorkTaskType, T, Set<ResourceRequirementItem>, DefaultWeightedEdge> classificationGraph;
    private final BiFunction<T, Set<ResourceRequirementItem>, Integer> tCapacityFunction;
    private final BiMap<ClassificationComponentTraversalMap<WorkTaskType, T, Set<ResourceRequirementItem>>, CycleSubspanGroup, Double> traversalQueryCacheMap = new HashBiMap<>();
    private final BiMap<Set<WorkTaskType>, CycleSubspanGroup, Map<CycleSubspan, Set<WorkProjectSeries>>> allocationsAcrossCacheMap = new HashBiMap<>();

    public WorkTaskTypeClassificationConcurrencySnapshot(
            Set<WorkProjectSeries> workProjectSeriesSnapshot,
            Map<Classification<WorkTaskType, T, Set<ResourceRequirementItem>>, Set<WorkProjectSeries>> classificationSetMap,
            ClassificationCacheMap<T> classificationAllocationCacheMap,
            Function<WorkTaskType, Set<WorkProjectSeries>> workProjectSeriesSetFunction,
            ClassificationGraph<WorkTaskType, T, Set<ResourceRequirementItem>, DefaultWeightedEdge> classificationGraph,
            BiFunction<T, Set<ResourceRequirementItem>, Integer> tCapacityFunction
    ) {
        logger.debug("New snapshot");
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.classificationSetMap = classificationSetMap;
        this.classificationAllocationCacheMap = classificationAllocationCacheMap;
        this.workProjectSeriesSetFunction = workProjectSeriesSetFunction;
        this.classificationGraph = classificationGraph;
        this.tCapacityFunction = tCapacityFunction;
    }

    @Override
    public Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup) {
        Classification<WorkTaskType, T, Set<ResourceRequirementItem>> classificationA = classificationGraph.getClassificationA(workTaskType);
        return getCycleOverlaps(classificationA, cycleSubSpanGroup);
    }

    @Override
    public ClassificationGraph<WorkTaskType, T, Set<ResourceRequirementItem>, DefaultWeightedEdge> getBandwidthClassificationGraph() {
        return classificationGraph;
    }

    @Override
    public Double compareComponentTraversal(ClassificationComponentTraversalMap<WorkTaskType, T, Set<ResourceRequirementItem>> concurrencyDeltaAndLimitMap, CycleSubspanGroup cycleSubspanGroup) {
        if (concurrencyDeltaAndLimitMap.isEmpty()) {
            logger.debug("Empty concurrencyDeltaAndLimit map.");
            return 0D;
        };
        if (traversalQueryCacheMap.containsKey(concurrencyDeltaAndLimitMap, cycleSubspanGroup)) return traversalQueryCacheMap.get(concurrencyDeltaAndLimitMap, cycleSubspanGroup);

        double firstResidual = 0D;
        double firstLimit = 0D;
        Double currentConcurrency = 0D;
        Integer currentLimit;
        boolean firstLayer = true;
        for (Map.Entry<Set<Classification<WorkTaskType, T, Set<ResourceRequirementItem>>>, List<Integer>> setListEntry : concurrencyDeltaAndLimitMap.entrySet()) {
            Set<Classification<WorkTaskType, T, Set<ResourceRequirementItem>>> classificationSet = setListEntry.getKey();
            List<Integer> deltaAndLimit = setListEntry.getValue();
            currentLimit = deltaAndLimit.get(1);
            for (Classification<WorkTaskType, T, Set<ResourceRequirementItem>> classification : classificationSet) {
                int sumConcurrencyThisClassification;
                Map<CycleSubspan, Set<WorkProjectSeries>> cycleSubspanSetMap = Optional.ofNullable(classificationAllocationCacheMap.get(classification))
                        .orElse(new HashMap<>());
                if (cycleSubspanSetMap.isEmpty()) {
                    sumConcurrencyThisClassification = 0;
                } else {
                    sumConcurrencyThisClassification = cycleSubspanGroup.getCycleSubSpans().stream()
                            .map(cycleSubspan -> cycleSubspanSetMap.getOrDefault(cycleSubspan, new HashSet<>()))
                            .map(setOfWorkProjectSeriesForSumming -> setOfWorkProjectSeriesForSumming.stream()
                                        .map(WorkProjectSeries::getWorkProjectSeriesSchema)
                                        .map(WorkProjectSeriesSchema::getProviderRequirementCount) // TODO: COUNT PROVIDERS OR ASSETS CORRECTLY DEPENDING ON WHAT KIND OF SNAPSHOT!!!
                                        .reduce(Integer::sum)
                                        .orElse(0))
                            .max(Integer::compareTo) // we only need to know the max concurrency across any CycleSubspan within this group.
                            .orElse(0); // Use 0 as a default value.
                }
                currentConcurrency += sumConcurrencyThisClassification;
            }
            if ((deltaAndLimit.get(0) + currentConcurrency) > currentLimit) {
                return Double.POSITIVE_INFINITY;
            }
            if (firstLayer) {
                firstResidual = currentLimit - currentConcurrency;
                firstLimit = currentLimit;
            }
            firstLayer = false;
        }

        traversalQueryCacheMap.put(concurrencyDeltaAndLimitMap, cycleSubspanGroup, firstResidual);
        return firstResidual; // TODO create an option to alter the preference for clumping (increases likelihood of smoothly completion) or spreading (results in lower peak concurrency)
    }

    @Override
    public Comparator<Classification<WorkTaskType, T, Set<ResourceRequirementItem>>> getWorkTaskTypeClassificationComparator() {
        return Comparator.comparing(workTaskTypeTSetClassification -> {
            Set<WorkProjectSeries> workProjectSeriesSet = classificationSetMap.get(workTaskTypeTSetClassification);
            Integer taskVolume = Optional.ofNullable(workProjectSeriesSet)
                    .orElse(new HashSet<>())
                    .stream()
                    .map(workProjectSeries -> workProjectSeries.getWorkProjectSeriesSchema().getDeliveryAllocationsPerCycle())
                    .reduce(Integer::sum)
                    .orElse(0);
            Integer capacity = workTaskTypeTSetClassification.getSetOfU().stream()
                    .map(t -> tCapacityFunction.apply(t, workTaskTypeTSetClassification.getClassificationReference()))
                    .reduce(Integer::sum)
                    .orElse(0);
            int spaceCapacity = capacity - taskVolume;
            return spaceCapacity;
        });
    }

    @Override
    public List<CycleSubspanGroup> getAllAllocatedCycleSubspanGroups(WorkTaskType workTaskType) {
        Classification<WorkTaskType, T, Set<ResourceRequirementItem>> classification = classificationGraph.getClassificationA(workTaskType);
        Set<WorkProjectSeries> workProjectSeries = classificationSetMap.get(classification);
        return workProjectSeries.stream()
                .map(WorkProjectSeries::getCycleSubspanGroupListView)
                .flatMap(Collection::stream)
                .toList();
    }


    private Set<WorkProjectSeries> getWorkProjectSeriesSet(WorkTaskType workTaskType) {
        return workProjectSeriesSetFunction.apply(workTaskType);
    }

    public boolean contains(WorkProjectSeries workProjectSeries) {
        return workProjectSeriesSnapshot.contains(workProjectSeries);
    }

    @Override
    public Map<CycleSubspan, Set<WorkProjectSeries>> getAllocationsAcross(CycleSubspanGroup cycleSubspanGroup, Set<WorkTaskType> setWorkTaskTypes) {
        Map<CycleSubspan, Set<WorkProjectSeries>> responseMap = allocationsAcrossCacheMap.get(setWorkTaskTypes, cycleSubspanGroup);
        if (responseMap == null) {
            Map<Classification<WorkTaskType, T, Set<ResourceRequirementItem>>, List<WorkTaskType>> classificationListMap = setWorkTaskTypes.stream().collect(Collectors.groupingBy(classificationGraph::getClassificationA));
            responseMap = cycleSubspanGroup.streamCycleSubspans()
                    .collect(Collectors.toMap(
                            Function.identity(),
                            cycleSubspan -> classificationListMap.keySet().stream()
                                    .map(classification -> classificationAllocationCacheMap.getOrDefault(classification, new HashMap<>()))
                                    .map(innerMap -> innerMap.getOrDefault(cycleSubspan, new HashSet<>()))
                                    .flatMap(Collection::stream)
                                    .collect(Collectors.toSet())
                    ));
        }
        return responseMap;
    }

    public Set<WorkProjectSeries> getCycleOverlaps(Classification<WorkTaskType, T, Set<ResourceRequirementItem>> subject, CycleSubspanGroup cycleSubSpanGroup) {
    Map<CycleSubspanGroup, Set<WorkProjectSeries>> subjectSpecificLessonTimeOverlaps = workTaskTypeBandwidthClassificationMapMap.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(subject, cycleSubSpanGroup));
    }

    private Set<WorkProjectSeries> buildNewOverlapCache(Classification<WorkTaskType, T, Set<ResourceRequirementItem>> subject, CycleSubspanGroup cycleSubSpanGroup) {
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
