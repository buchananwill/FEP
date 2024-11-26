package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Function;

public class WorkTaskTypeClassificationConcurrencySnapshot<T extends LongIdentifiable> implements WorkTaskTypeConcurrencySnapshot<T> {

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeClassificationConcurrencySnapshot.class);

    private final Set<WorkProjectSeries> workProjectSeriesSnapshot;
    private final Map<Integer, Set<WorkProjectSeries>> classificationSetMap;
    private final Map<Integer, Map<CycleSubspan, Set<WorkProjectSeries>>> classificationAllocationCacheMap;
    private final Map<Integer, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> workTaskTypeClassificationMapMap = new HashMap<>();
    private final Function<Integer, Integer> workTaskTypeToClassificationIdFunction;

    public WorkTaskTypeClassificationConcurrencySnapshot(
            Set<WorkProjectSeries> workProjectSeriesSnapshot,
            Map<Integer, Set<WorkProjectSeries>> workTaskTypeClassificationSetMap,
            Map<Integer, Map<CycleSubspan, Set<WorkProjectSeries>>> classificationAllocationCacheMap,
            Function<Integer, Integer> workTaskTypeToClassificationIdFunction
    ) {
        this.workTaskTypeToClassificationIdFunction = workTaskTypeToClassificationIdFunction;
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.classificationSetMap = workTaskTypeClassificationSetMap;
        this.classificationAllocationCacheMap = classificationAllocationCacheMap;
    }

    @Override
    public Set<WorkProjectSeries> getCycleOverlapsForWorkTaskType(Integer workTaskType, CycleSubspanGroup cycleSubSpanGroup) {
        Integer classificationA = workTaskTypeToClassificationIdFunction.apply(workTaskType);
        return getCycleOverlapsForClassification(classificationA, cycleSubSpanGroup);
    }

    @Override
    public List<CycleSubspanGroup> getAllAllocatedCycleSubspanGroups(Integer workTaskType) {
        Integer classification = workTaskTypeToClassificationIdFunction.apply(workTaskType);
        Set<WorkProjectSeries> workProjectSeries = classificationSetMap.get(classification);
        return workProjectSeries.stream()
                .map(WorkProjectSeries::getCycleSubspanGroupListView)
                .flatMap(Collection::stream)
                .toList();
    }


    public boolean contains(WorkProjectSeries workProjectSeries) {
        return workProjectSeriesSnapshot.contains(workProjectSeries);
    }

    public Set<WorkProjectSeries> getCycleOverlapsForClassification(Integer classificationId, CycleSubspanGroup cycleSubSpanGroup) {
    Map<CycleSubspanGroup, Set<WorkProjectSeries>> subjectSpecificLessonTimeOverlaps = workTaskTypeClassificationMapMap.computeIfAbsent(classificationId, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(classificationId, cycleSubSpanGroup));
    }

    private Set<WorkProjectSeries> buildNewOverlapCache(Integer classificationId, CycleSubspanGroup cycleSubSpanGroup) {
        Map<CycleSubspan, Set<WorkProjectSeries>> classificationOverlapCache = classificationAllocationCacheMap.computeIfAbsent(classificationId, k -> new HashMap<>());
        Set<CycleSubspan> cycleSubSpans = cycleSubSpanGroup.getCycleSubSpans();
        Set<WorkProjectSeries> set = new HashSet<>();
        for (CycleSubspan cycleSubspan : cycleSubSpans) {
            Set<WorkProjectSeries> workProjectSeries = classificationOverlapCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
            set.addAll(workProjectSeries);
        }
        return set;
    }

}
