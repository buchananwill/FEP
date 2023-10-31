package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;

import java.util.*;
import java.util.stream.Collectors;

public class LessonCyclesSnapshot implements SubjectConcurrencySnapshot {

    private final Set<LessonCycle> lessonCyclesSnapshot;
    private final Map<ServiceProductCategory, Map<CycleSubSpan, Set<LessonCycle>>> exclusionCacheSnapshot;
    private final Map<ServiceProductCategory, Map<CombinedCycleSubSpan, Set<LessonCycle>>> lessonTimeCycleOverlapCache = new HashMap<>();

    public LessonCyclesSnapshot(
            Set<LessonCycle> lessonCyclesSnapshot,
            HashMap<ServiceProductCategory, Map<CycleSubSpan, Set<LessonCycle>>> exclusionCacheSnapshot
    ) {
        this.lessonCyclesSnapshot = lessonCyclesSnapshot;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
    }

    public boolean contains(LessonCycle lessonCycle) {
        return lessonCyclesSnapshot.contains(lessonCycle);
    }


    @Override
    public int getMaxConcurrency(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan) {
        Optional<Integer> maxConcurrency = combinedCycleSubSpan.streamPeriods()
                .map(timetablePeriod -> this.getConcurrency(subject, timetablePeriod))
                .max(Comparator.naturalOrder());
        return maxConcurrency.orElse(0);
    }

@Override
    public Set<LessonCycle> getCycleOverlaps(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan) {
    Map<CombinedCycleSubSpan, Set<LessonCycle>> subjectSpecificLessonTimeOverlaps = lessonTimeCycleOverlapCache.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(combinedCycleSubSpan, k -> this.buildNewOverlapCache(subject, combinedCycleSubSpan));
    }

    private Set<LessonCycle> buildNewOverlapCache(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan) {
        Map<CycleSubSpan, Set<LessonCycle>> subjectExclusionCache = exclusionCacheSnapshot.computeIfAbsent(subject, k -> new HashMap<>());

        return combinedCycleSubSpan.streamPeriods()
                .map(timetablePeriod -> subjectExclusionCache.computeIfAbsent(timetablePeriod, k-> new HashSet<>()))
                .flatMap(Set::stream)
                .collect(Collectors.toSet());

    }

    @Override
    public List<ServiceProductCategory> getAllSubjects() {
        return lessonCyclesSnapshot.stream()
                .map(LessonCycle::getCourse)
                .map(ServiceProductCycleSchema::getServiceProductType)
                .map(ServiceProductType::getProductBasis)
                .collect(Collectors.toSet())
                .stream().toList();
    }

    @Override
    public int getConcurrency(ServiceProductCategory subject, CycleSubSpan cycleSubSpan) {
        return lessonCyclesSnapshot.stream()
                .filter(lessonCycle -> lessonCycle.getSubject().equals(subject))
                .filter(lessonCycle ->
                    lessonCycle.stream().anyMatch(timetablePeriod2 -> timetablePeriod2.equals(cycleSubSpan))
                )
                .mapToInt(LessonCycle::getRequiredTeachersNumber)
                .sum();
    }

}
