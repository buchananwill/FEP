package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.EducationScheduling.Filters;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LessonCyclesSnapshot implements SubjectConcurrency{

    private final Set<LessonCycle> lessonCyclesSnapshot;
    private final HashMap<AcademicSubject, Map<TimetablePeriod, Set<LessonCycle>>> exclusionCacheSnapshot;

    public LessonCyclesSnapshot(
            Set<LessonCycle> lessonCyclesSnapshot,
            HashMap<AcademicSubject, Map<TimetablePeriod, Set<LessonCycle>>> exclusionCacheSnapshot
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
    public Set<LessonCycle> getExclusions(AcademicSubject subject, LessonTime lessonTime) {
        Set<LessonCycle> allExclusions = new HashSet<>();
        Map<TimetablePeriod, Set<LessonCycle>> subjectExclusionCache = exclusionCacheSnapshot.get(subject);
        if (subjectExclusionCache == null || subjectExclusionCache.isEmpty()) return allExclusions;

        lessonTime.streamPeriods().forEach(timetablePeriod -> {
            if (subjectExclusionCache.containsKey(timetablePeriod)) allExclusions.addAll(subjectExclusionCache.get(timetablePeriod));
        });

        return allExclusions;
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
    public int getConcurrency(AcademicSubject subject, TimetablePeriod timetablePeriod) {
        return lessonCyclesSnapshot.stream()
                .filter(lessonCycle -> lessonCycle.getSubject().equals(subject))
                .filter(lessonCycle ->
                    lessonCycle.stream().anyMatch(timetablePeriod2 -> timetablePeriod2.equals(timetablePeriod))
                )
                .mapToInt(LessonCycle::getRequiredTeachersNumber)
                .sum();
    }

}
