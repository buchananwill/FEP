package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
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
    private final Map<Long, Set<WorkProjectSeries>> classificationSetMap;
    private final Map<Long, Map<CycleSubspan, Set<WorkProjectSeries>>> classificationAllocationCacheMap;
    private final Map<Long, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> workTaskTypeClassificationMapMap = new HashMap<>();
    private final Function<WorkTaskType, Long> workTaskTypeToClassificationIdFunction;

    public WorkTaskTypeClassificationConcurrencySnapshot(
            Set<WorkProjectSeries> workProjectSeriesSnapshot,
            Map<Long, Set<WorkProjectSeries>> workTaskTypeClassificationSetMap,
            Map<Long, Map<CycleSubspan, Set<WorkProjectSeries>>> classificationAllocationCacheMap,
            Function<WorkTaskType, Long> workTaskTypeToClassificationIdFunction
    ) {
        this.workTaskTypeToClassificationIdFunction = workTaskTypeToClassificationIdFunction;
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.classificationSetMap = workTaskTypeClassificationSetMap;
        this.classificationAllocationCacheMap = classificationAllocationCacheMap;
    }

    @Override
    public Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup) {
        Long classificationA = workTaskTypeToClassificationIdFunction.apply(workTaskType);
        return getCycleOverlaps(classificationA, cycleSubSpanGroup);
    }

    @Override
    public List<CycleSubspanGroup> getAllAllocatedCycleSubspanGroups(WorkTaskType workTaskType) {
        Long classification = workTaskTypeToClassificationIdFunction.apply(workTaskType);
        Set<WorkProjectSeries> workProjectSeries = classificationSetMap.get(classification);
        return workProjectSeries.stream()
                .map(WorkProjectSeries::getCycleSubspanGroupListView)
                .flatMap(Collection::stream)
                .toList();
    }


    public boolean contains(WorkProjectSeries workProjectSeries) {
        return workProjectSeriesSnapshot.contains(workProjectSeries);
    }

    public Set<WorkProjectSeries> getCycleOverlaps(Long classificationId, CycleSubspanGroup cycleSubSpanGroup) {
    Map<CycleSubspanGroup, Set<WorkProjectSeries>> subjectSpecificLessonTimeOverlaps = workTaskTypeClassificationMapMap.computeIfAbsent(classificationId, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(classificationId, cycleSubSpanGroup));
    }

    private Set<WorkProjectSeries> buildNewOverlapCache(Long classificationId, CycleSubspanGroup cycleSubSpanGroup) {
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
