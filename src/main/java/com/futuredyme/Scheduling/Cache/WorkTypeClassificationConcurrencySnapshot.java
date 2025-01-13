package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTypeConcurrencySnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Function;

public class WorkTypeClassificationConcurrencySnapshot<T extends LongIdentifiable> implements WorkTypeConcurrencySnapshot<T> {

    private static final Logger logger = LoggerFactory.getLogger(WorkTypeClassificationConcurrencySnapshot.class);

    private final Set<WorkProjectSeriesFactory> workProjectSeriesSnapshot;
    private final Map<Integer, Set<WorkProjectSeriesFactory>> classificationSetMap;
    private final Map<Integer, Map<Integer, Set<WorkProjectSeriesFactory>>> classificationToCycleSubspanIndexAllocationCacheMap;
    private final Map<Integer, Map<CycleSubspanGroupIndexDto, Set<WorkProjectSeriesFactory>>> workTypeIndexCsgIndexWpsfSetMap = new HashMap<>();
    private final Map<Integer, List<CycleSubspanGroupIndexDto>> allAllocatedCycleSubspanGroups = new HashMap<>();
    private final Function<Integer, Integer> workTypeIndexToClassificationIndexFunction;

    public WorkTypeClassificationConcurrencySnapshot(
            Set<WorkProjectSeriesFactory> workProjectSeriesSnapshot,
            Map<Integer, Set<WorkProjectSeriesFactory>> workTypeClassificationIndexMap,
            Map<Integer, Map<Integer, Set<WorkProjectSeriesFactory>>> classificationToCycleSubspanIndexAllocationCacheMap,
            Function<Integer, Integer> workTypeToClassificationIdFunction
    ) {
        this.workTypeIndexToClassificationIndexFunction = workTypeToClassificationIdFunction;
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.classificationSetMap = workTypeClassificationIndexMap;
        this.classificationToCycleSubspanIndexAllocationCacheMap = classificationToCycleSubspanIndexAllocationCacheMap;
    }

    @Override
    public Set<WorkProjectSeriesFactory> getCycleOverlapsForWorkType(Integer workTypeIndex, CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        Integer classificationA = workTypeIndexToClassificationIndexFunction.apply(workTypeIndex);
        return getCycleOverlapsForClassification(classificationA, cycleSubSpanGroup);
    }

    @Override
    public List<CycleSubspanGroupIndexDto> getAllAllocatedCycleSubspanGroups(Integer workTypeIndex) {
        Integer classification = workTypeIndexToClassificationIndexFunction.apply(workTypeIndex);
        return allAllocatedCycleSubspanGroups.computeIfAbsent(classification, k -> {
        Set<WorkProjectSeriesFactory> workProjectSeries = classificationSetMap.get(classification);
        return workProjectSeries.stream()
                .map(WorkProjectSeriesFactory::getAllocationSet)
                .flatMap(Collection::stream)
                .toList();
        });
    }


    public boolean contains(WorkProjectSeriesFactory workProjectSeries) {
        return workProjectSeriesSnapshot.contains(workProjectSeries);
    }

    public Set<WorkProjectSeriesFactory> getCycleOverlapsForClassification(Integer classificationId, CycleSubspanGroupIndexDto cycleSubSpanGroup) {
    Map<CycleSubspanGroupIndexDto, Set<WorkProjectSeriesFactory>> subjectSpecificLessonTimeOverlaps = workTypeIndexCsgIndexWpsfSetMap.computeIfAbsent(classificationId, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(classificationId, cycleSubSpanGroup));
    }

    private Set<WorkProjectSeriesFactory> buildNewOverlapCache(Integer classificationId, CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        Map<Integer, Set<WorkProjectSeriesFactory>> classificationOverlapCache = classificationToCycleSubspanIndexAllocationCacheMap.computeIfAbsent(classificationId, k -> new HashMap<>());
        Set<Integer> cycleSubSpans = cycleSubSpanGroup.getCycleSubspanIndexIntSetZeroIndexed();
        Set<WorkProjectSeriesFactory> set = new HashSet<>();
        for (Integer cycleSubspan : cycleSubSpans) {
            Set<WorkProjectSeriesFactory> workProjectSeries = classificationOverlapCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
            set.addAll(workProjectSeries);
        }
        return set;
    }

}
