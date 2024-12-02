package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Function;

public class WorkTaskTypeClassificationConcurrencySnapshot<T extends LongIdentifiable> implements WorkTaskTypeConcurrencySnapshot<T> {

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeClassificationConcurrencySnapshot.class);

    private final Set<WorkProjectSeriesFactory> workProjectSeriesSnapshot;
    private final Map<Integer, Set<WorkProjectSeriesFactory>> classificationSetMap;
    private final Map<Integer, Map<Integer, Set<WorkProjectSeriesFactory>>> classificationToCycleSubspanIndexAllocationCacheMap;
    private final Map<Integer, Map<CycleSubspanGroupIndexDto, Set<WorkProjectSeriesFactory>>> workTaskTypeClassificationMapMap = new HashMap<>();
    private final Map<Integer, List<CycleSubspanGroupIndexDto>> allAllocatedCycleSubspanGroups = new HashMap<>();
    private final Function<Integer, Integer> workTaskTypeToClassificationIdFunction;

    public WorkTaskTypeClassificationConcurrencySnapshot(
            Set<WorkProjectSeriesFactory> workProjectSeriesSnapshot,
            Map<Integer, Set<WorkProjectSeriesFactory>> workTaskTypeClassificationSetMap,
            Map<Integer, Map<Integer, Set<WorkProjectSeriesFactory>>> classificationToCycleSubspanIndexAllocationCacheMap,
            Function<Integer, Integer> workTaskTypeToClassificationIdFunction
    ) {
        this.workTaskTypeToClassificationIdFunction = workTaskTypeToClassificationIdFunction;
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.classificationSetMap = workTaskTypeClassificationSetMap;
        this.classificationToCycleSubspanIndexAllocationCacheMap = classificationToCycleSubspanIndexAllocationCacheMap;
    }

    @Override
    public Set<WorkProjectSeriesFactory> getCycleOverlapsForWorkTaskType(Integer workTaskType, CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        Integer classificationA = workTaskTypeToClassificationIdFunction.apply(workTaskType);
        return getCycleOverlapsForClassification(classificationA, cycleSubSpanGroup);
    }

    @Override
    public List<CycleSubspanGroupIndexDto> getAllAllocatedCycleSubspanGroups(Integer workTaskType) {
        Integer classification = workTaskTypeToClassificationIdFunction.apply(workTaskType);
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
    Map<CycleSubspanGroupIndexDto, Set<WorkProjectSeriesFactory>> subjectSpecificLessonTimeOverlaps = workTaskTypeClassificationMapMap.computeIfAbsent(classificationId, k -> new HashMap<>());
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
