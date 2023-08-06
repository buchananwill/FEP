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

public class LessonCycles implements SimpleRegistryQueries<LessonCycle>{

    private final Set<LessonCycle> allLessonCycles = new HashSet<>();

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
        return allLessonCycles.add(lessonCycle);
    }

    private void addTimetablePeriodToCache(TimetablePeriod period, LessonCycle lessonCycle, HashMap<AcademicSubject, Map<TimetablePeriod, Set<LessonCycle>>> exclusionCache) {
        AcademicSubject subject = lessonCycle.getSubject();
        if (!exclusionCache.containsKey(subject)) exclusionCache.put(subject, new HashMap<>());
        Map<TimetablePeriod, Set<LessonCycle>> subjectExclusionCache = exclusionCache.get(subject);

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

    public SubjectConcurrency getRegistrySnapshot() {
        HashMap<AcademicSubject, Map<TimetablePeriod, Set<LessonCycle>>> exclusionCache = new HashMap<>();
        for (LessonCycle lessonCycle:allLessonCycles
             ) {
        lessonCycle.stream().forEach(tPeriod -> this.addTimetablePeriodToCache(tPeriod, lessonCycle, exclusionCache));;
        }


        return new LessonCyclesSnapshot(
                new HashSet<>(allLessonCycles),
                new HashMap<>(exclusionCache)
        );
    }










}
