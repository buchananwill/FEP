package com.futuredyme.Data.Registry;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Filters;
import com.futuredyme.Data.EducationScheduling.LessonCycle;
import com.futuredyme.Data.Interface.Student;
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

    private Stream<LessonCycle> stream(){
        return lessonCyclesSnapshot.stream();
    }




    public List<LessonCycle> getCyclesForStudent(Student student) {
        return stream().filter(cycle -> Filters.cycleContainsStudent(cycle, student)).toList();
    }

    public Set<TimetablePeriod> getPeriodsForStudent(Student student) {
        return getCyclesForStudent(student).stream()
                .flatMap(LessonCycle::stream)
                .collect(Collectors.toSet());
    }


    @Override
    public int getMaxConcurrency(AcademicSubject subject, LessonTime lessonTime) {
        Optional<Integer> maxConcurrency = lessonTime.streamPeriods()
                .map(timetablePeriod -> {
                    return this.getConcurrency(subject, timetablePeriod);
                })
                .max(Comparator.naturalOrder());
        return maxConcurrency.orElse(0);
    }

@Override
    public Set<LessonCycle> getExclusions(AcademicSubject subject, LessonTime lessonTime) {
        Set<LessonCycle> allExclusions = new HashSet<>();
        Map<TimetablePeriod, Set<LessonCycle>> subjectExclusionCache = exclusionCacheSnapshot.get(subject);
        if (subjectExclusionCache == null || subjectExclusionCache.isEmpty()) return allExclusions;

        lessonTime.streamPeriods().forEach(tPeriod -> {
            if (subjectExclusionCache.containsKey(tPeriod)) allExclusions.addAll(subjectExclusionCache.get(tPeriod));
        }
        );
        return allExclusions;
    }

    @Override
    public int getConcurrency(AcademicSubject subject, TimetablePeriod timetablePeriod) {
        return (int) lessonCyclesSnapshot.stream()
                .filter(lessonCycle -> lessonCycle.getSubject().equals(subject))
                .flatMap(LessonCycle::stream)
                .filter(period -> period.equals(timetablePeriod))
                .count();
    }

}
