package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTypeConcurrencySnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Function;

public class WorkTypeClassificationConcurrencySnapshot<T extends LongIdentifiable> implements WorkTypeConcurrencySnapshot<T> {

    private static final Logger logger = LoggerFactory.getLogger(WorkTypeClassificationConcurrencySnapshot.class);

    private final Set<WorkProjectFactory> workProjectSnapshot;
    private final Map<Integer, Set<WorkProjectFactory>> classificationSetMap;
    private final Map<Integer, Map<Integer, Set<WorkProjectFactory>>> classificationToCycleSubspanIndexAllocationCacheMap;
    private final Map<Integer, Map<CycleSubspanGroupIndexDto, Set<WorkProjectFactory>>> workTypeIndexCsgIndexWpsfSetMap = new HashMap<>();
    private final Map<Integer, List<CycleSubspanGroupIndexDto>> allAllocatedCycleSubspanGroups = new HashMap<>();
    private final Function<Integer, Integer> workTypeIndexToClassificationIndexFunction;

    public WorkTypeClassificationConcurrencySnapshot(
            Set<WorkProjectFactory> workProjectSnapshot,
            Map<Integer, Set<WorkProjectFactory>> workTypeClassificationIndexMap,
            Map<Integer, Map<Integer, Set<WorkProjectFactory>>> classificationToCycleSubspanIndexAllocationCacheMap,
            Function<Integer, Integer> workTypeToClassificationIdFunction
    ) {
        this.workTypeIndexToClassificationIndexFunction = workTypeToClassificationIdFunction;
        this.workProjectSnapshot = workProjectSnapshot;
        this.classificationSetMap = workTypeClassificationIndexMap;
        this.classificationToCycleSubspanIndexAllocationCacheMap = classificationToCycleSubspanIndexAllocationCacheMap;
    }

    @Override
    public Set<WorkProjectFactory> getCycleOverlapsForWorkType(Integer workTypeIndex, CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        Integer classificationA = workTypeIndexToClassificationIndexFunction.apply(workTypeIndex);
        return getCycleOverlapsForClassification(classificationA, cycleSubSpanGroup);
    }

    @Override
    public List<CycleSubspanGroupIndexDto> getAllAllocatedCycleSubspanGroups(Integer workTypeIndex) {
        Integer classification = workTypeIndexToClassificationIndexFunction.apply(workTypeIndex);
        return allAllocatedCycleSubspanGroups.computeIfAbsent(classification, k -> {
        Set<WorkProjectFactory> workProject = classificationSetMap.get(classification);
        return workProject.stream()
                .map(WorkProjectFactory::getAllocationSet)
                .flatMap(Collection::stream)
                .toList();
        });
    }


    public boolean contains(WorkProjectFactory workProject) {
        return workProjectSnapshot.contains(workProject);
    }

    public Set<WorkProjectFactory> getCycleOverlapsForClassification(Integer classificationId, CycleSubspanGroupIndexDto cycleSubSpanGroup) {
    Map<CycleSubspanGroupIndexDto, Set<WorkProjectFactory>> subjectSpecificLessonTimeOverlaps = workTypeIndexCsgIndexWpsfSetMap.computeIfAbsent(classificationId, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(classificationId, cycleSubSpanGroup));
    }

    private Set<WorkProjectFactory> buildNewOverlapCache(Integer classificationId, CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        Map<Integer, Set<WorkProjectFactory>> classificationOverlapCache = classificationToCycleSubspanIndexAllocationCacheMap.computeIfAbsent(classificationId, k -> new HashMap<>());
        Set<Integer> cycleSubSpans = cycleSubSpanGroup.getCycleSubspanIndexIntSetZeroIndexed();
        Set<WorkProjectFactory> set = new HashSet<>();
        for (Integer cycleSubspan : cycleSubSpans) {
            Set<WorkProjectFactory> workProject = classificationOverlapCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
            set.addAll(workProject);
        }
        return set;
    }

}
