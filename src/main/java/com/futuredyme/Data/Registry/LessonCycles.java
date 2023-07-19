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

public class LessonCycles implements SimpleRegistryQueries<LessonCycle>, SubjectConcurrency{

    private final Set<LessonCycle> allLessonCycles = new HashSet<>();
    private final HashMap<AcademicSubject, Map<TimetablePeriod, Set<LessonCycle>>> exclusionCache = new HashMap<>();

    public Set<LessonCycle> getAllEntries() {
        return new HashSet<>(allLessonCycles);
    }

    public boolean contains(LessonCycle lessonCycle) {
        return allLessonCycles.contains(lessonCycle);
    }

    public Stream<LessonCycle> stream(){
        return allLessonCycles.stream();
    }

    public void enrollStudentInCycle(Student student, LessonCycle lessonCycle) {
        System.out.println("Not yet implemented - enroll student.");
    }

    public void unEnrollStudentFromCycle(Student student, LessonCycle lessonCycle) {
        System.out.println("Not yet implemented - un-enroll student.");
    }

    public boolean remove(LessonCycle lessonCycle) {
        return allLessonCycles.remove(lessonCycle);
    }

    public boolean add(LessonCycle lessonCycle) {
        // ExclusionCache is dependent on LessonCycle being immutable with respect to the Lesson Times it contains.
        if (allLessonCycles.add(lessonCycle)) {
            lessonCycle.stream().forEach(tPeriod -> this.addTimetablePeriodToCache(tPeriod, lessonCycle));;
            return true;
        } else return false;
    }

    private void addTimetablePeriodToCache(TimetablePeriod period, LessonCycle lessonCycle) {
        AcademicSubject subject = lessonCycle.getSubject();
        if (!exclusionCache.containsKey(subject)) exclusionCache.put(subject, new HashMap<>());
        Map<TimetablePeriod, Set<LessonCycle>> subjectExclusionCache = exclusionCache.get(lessonCycle.getSubject());

        if (!subjectExclusionCache.containsKey(period)) subjectExclusionCache.put(period, new HashSet<>());

        Set<LessonCycle> excludedCycles = subjectExclusionCache.get(period);
        excludedCycles.add(lessonCycle);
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
    public int getExclusionIncrease(LessonCycle lessonCycle, LessonTime lessonTime) {
//        Suppose lessonCycle wants to add lessonTime to its allocation. How many new tessellation exclusions will that create?
        Set<LessonCycle> existingExclusions = getExistingExclusions(lessonCycle);
        Set<LessonCycle> possibleNewExclusions = getExclusions(lessonCycle.getSubject(), lessonTime);
        possibleNewExclusions.removeAll(existingExclusions);

        return possibleNewExclusions.size();
    }

    private Set<LessonCycle> getExistingExclusions(LessonCycle lessonCycle) {
//        For a Lesson Cycle that is not yet in the registry, returns a set of Lesson Cycles in the registry that it already excludes.
        Set<LessonCycle> existingExclusions = new HashSet<>();
        lessonCycle.getAllLessons().forEach(lessonTime -> existingExclusions.addAll(getExclusions(lessonCycle.getSubject(), lessonTime)));
        return existingExclusions;
    }

    private Set<LessonCycle> getExclusions(AcademicSubject subject, LessonTime lessonTime) {
        Set<LessonCycle> allExclusions = new HashSet<>();
        Map<TimetablePeriod, Set<LessonCycle>> subjectExclusionCache = exclusionCache.get(subject);
        if (subjectExclusionCache == null || subjectExclusionCache.isEmpty()) return allExclusions;

        lessonTime.streamPeriods().forEach(tPeriod -> {
            if (subjectExclusionCache.containsKey(tPeriod)) allExclusions.addAll(subjectExclusionCache.get(tPeriod));
        }
        );
        return allExclusions;
    }

    @Override
    public int getConcurrency(AcademicSubject subject, TimetablePeriod timetablePeriod) {
        return (int) allLessonCycles.stream()
                .filter(lessonCycle -> lessonCycle.getSubject().equals(subject))
                .flatMap(LessonCycle::stream)
                .filter(period -> period.equals(timetablePeriod))
                .count();
    }

}
