package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Filters;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Registry.RegistryReadQueries;
import com.futuredyme.Data.Registry.RegistryWriteQueries;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LessonCycleRegistry implements RegistryReadQueries<LessonCycle>, RegistryWriteQueries<LessonCycle> {

    private final Set<LessonCycle> allLessonCycles = new HashSet<>();

    private LessonCyclesSnapshot currentSnapshot;

    public Set<LessonCycle> getAllEntries() {
        return new HashSet<>(allLessonCycles);
    }

    public boolean contains(LessonCycle lessonCycle) {
        return allLessonCycles.contains(lessonCycle);
    }

    public Stream<LessonCycle> stream(){
        return allLessonCycles.stream();
    }

    public synchronized void enrollStudentInCycle(Student student, LessonCycle lessonCycle) {
        lessonCycle.enrollStudent(student);
    }

    public synchronized void unEnrollStudentFromCycle(Student student, LessonCycle lessonCycle) {
        lessonCycle.enrollStudent(student);
    }

    @Override
    public synchronized boolean removeEntry(LessonCycle lessonCycle) {
        boolean stateChange = allLessonCycles.remove(lessonCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }

    @Override
    public synchronized boolean addEntry(LessonCycle lessonCycle) {
        boolean stateChange = allLessonCycles.add(lessonCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }
    public synchronized boolean removeLessonFromCycle(LessonTime lessonTime, LessonCycle lessonCycle) {
        boolean stateChange = lessonCycle.removeLesson(lessonTime);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }

    public synchronized boolean addLessonToCycle(LessonTime lessonTime, LessonCycle lessonCycle) {
        boolean stateChange = lessonCycle.addLesson(lessonTime);
        if (stateChange) currentSnapshot = null;
        return stateChange;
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

    public synchronized SubjectConcurrency getRegistrySnapshot() {
        if (currentSnapshot==null) {
            HashMap<AcademicSubject, Map<TimetablePeriod, Set<LessonCycle>>> exclusionCache = new HashMap<>();
            for (LessonCycle lessonCycle : allLessonCycles
            ) {
                lessonCycle.stream().forEach(tPeriod -> this.addTimetablePeriodToCache(tPeriod, lessonCycle, exclusionCache));
                ;
            }
            currentSnapshot = new LessonCyclesSnapshot(
                    new HashSet<>(allLessonCycles),
                    new HashMap<>(exclusionCache)
            );
        }

        return currentSnapshot;
    }










}
