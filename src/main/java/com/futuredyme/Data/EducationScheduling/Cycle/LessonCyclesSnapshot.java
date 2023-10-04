package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.Scheduling.Models.CombinedCycleTimeSpan;
import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;

import java.util.*;
import java.util.stream.Collectors;

public class LessonCyclesSnapshot implements SubjectConcurrencySnapshot {

    private final Set<LessonCycle> lessonCyclesSnapshot;
    private final Map<AcademicSubject, Map<CycleTimeSpan, Set<LessonCycle>>> exclusionCacheSnapshot;
    private final Map<AcademicSubject, Map<CombinedCycleTimeSpan, Set<LessonCycle>>> lessonTimeCycleOverlapCache = new HashMap<>();

    public LessonCyclesSnapshot(
            Set<LessonCycle> lessonCyclesSnapshot,
            HashMap<AcademicSubject, Map<CycleTimeSpan, Set<LessonCycle>>> exclusionCacheSnapshot
    ) {
        this.lessonCyclesSnapshot = lessonCyclesSnapshot;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
    }

    public boolean contains(LessonCycle lessonCycle) {
        return lessonCyclesSnapshot.contains(lessonCycle);
    }


    @Override
    public int getMaxConcurrency(AcademicSubject subject, CombinedCycleTimeSpan combinedCycleTimeSpan) {
        Optional<Integer> maxConcurrency = combinedCycleTimeSpan.streamPeriods()
                .map(timetablePeriod -> this.getConcurrency(subject, timetablePeriod))
                .max(Comparator.naturalOrder());
        return maxConcurrency.orElse(0);
    }

@Override
    public Set<LessonCycle> getCycleOverlaps(AcademicSubject subject, CombinedCycleTimeSpan combinedCycleTimeSpan) {
    Map<CombinedCycleTimeSpan, Set<LessonCycle>> subjectSpecificLessonTimeOverlaps = lessonTimeCycleOverlapCache.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(combinedCycleTimeSpan, k -> this.buildNewOverlapCache(subject, combinedCycleTimeSpan));
    }

    private Set<LessonCycle> buildNewOverlapCache(AcademicSubject subject, CombinedCycleTimeSpan combinedCycleTimeSpan) {
        Map<CycleTimeSpan, Set<LessonCycle>> subjectExclusionCache = exclusionCacheSnapshot.computeIfAbsent(subject, k -> new HashMap<>());

        return combinedCycleTimeSpan.streamPeriods()
                .map(timetablePeriod -> subjectExclusionCache.computeIfAbsent(timetablePeriod, k-> new HashSet<>()))
                .flatMap(Set::stream)
                .collect(Collectors.toSet());

    }

    @Override
    public List<AcademicSubject> getAllSubjects() {
        return lessonCyclesSnapshot.stream()
                .map(LessonCycle::getCourse)
                .map(Course::getCurriculum)
                .map(Curriculum::academicSubject)
                .collect(Collectors.toSet())
                .stream().toList();
    }

    @Override
    public int getConcurrency(AcademicSubject subject, CycleTimeSpan cycleTimeSpan) {
        return lessonCyclesSnapshot.stream()
                .filter(lessonCycle -> lessonCycle.getSubject().equals(subject))
                .filter(lessonCycle ->
                    lessonCycle.stream().anyMatch(timetablePeriod2 -> timetablePeriod2.equals(cycleTimeSpan))
                )
                .mapToInt(LessonCycle::getRequiredTeachersNumber)
                .sum();
    }

}
