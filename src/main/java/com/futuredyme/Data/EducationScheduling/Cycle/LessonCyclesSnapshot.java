package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.CycleDivision;

import java.util.*;
import java.util.stream.Collectors;

public class LessonCyclesSnapshot implements SubjectConcurrencySnapshot {

    private final Set<LessonCycle> lessonCyclesSnapshot;
    private final Map<AcademicSubject, Map<CycleDivision, Set<LessonCycle>>> exclusionCacheSnapshot;
    private final Map<AcademicSubject, Map<LessonTime, Set<LessonCycle>>> lessonTimeCycleOverlapCache = new HashMap<>();

    public LessonCyclesSnapshot(
            Set<LessonCycle> lessonCyclesSnapshot,
            HashMap<AcademicSubject, Map<CycleDivision, Set<LessonCycle>>> exclusionCacheSnapshot
    ) {
        this.lessonCyclesSnapshot = lessonCyclesSnapshot;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
    }

    public boolean contains(LessonCycle lessonCycle) {
        return lessonCyclesSnapshot.contains(lessonCycle);
    }


    @Override
    public int getMaxConcurrency(AcademicSubject subject, LessonTime lessonTime) {
        Optional<Integer> maxConcurrency = lessonTime.streamPeriods()
                .map(timetablePeriod -> this.getConcurrency(subject, timetablePeriod))
                .max(Comparator.naturalOrder());
        return maxConcurrency.orElse(0);
    }

@Override
    public Set<LessonCycle> getCycleOverlaps(AcademicSubject subject, LessonTime lessonTime) {
    Map<LessonTime, Set<LessonCycle>> subjectSpecificLessonTimeOverlaps = lessonTimeCycleOverlapCache.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(lessonTime, k -> this.buildNewOverlapCache(subject, lessonTime));
    }

    private Set<LessonCycle> buildNewOverlapCache(AcademicSubject subject, LessonTime lessonTime) {
        Map<CycleDivision, Set<LessonCycle>> subjectExclusionCache = exclusionCacheSnapshot.computeIfAbsent(subject, k -> new HashMap<>());

        return lessonTime.streamPeriods()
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
    public int getConcurrency(AcademicSubject subject, CycleDivision cycleDivision) {
        return lessonCyclesSnapshot.stream()
                .filter(lessonCycle -> lessonCycle.getSubject().equals(subject))
                .filter(lessonCycle ->
                    lessonCycle.stream().anyMatch(timetablePeriod2 -> timetablePeriod2.equals(cycleDivision))
                )
                .mapToInt(LessonCycle::getRequiredTeachersNumber)
                .sum();
    }

}
