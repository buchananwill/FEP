package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Filters;

import com.futuredyme.Data.Party.Type.Person;
import com.futuredyme.Data.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Scheduling.Models.CycleSubSpan;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LessonCycleRegistry {

    private final Set<LessonCycle> allLessonCycles = new HashSet<>();

    private final HashMap<AcademicSubject, Map<CycleSubSpan, Set<LessonCycle>>> exclusionCache = new HashMap<>();

    private LessonCyclesSnapshot currentSnapshot;

    public Set<LessonCycle> getAllLessonCycles() {
        return new HashSet<>(allLessonCycles);
    }

    public Stream<LessonCycle> stream(){
        return allLessonCycles.stream();
    }

    public synchronized void enrollPersonInCycle(Person person, LessonCycle lessonCycle) {
        lessonCycle.enrollPerson(person);
    }

    public synchronized void unEnrollPersonFromCycle(Person person, LessonCycle lessonCycle) {
        lessonCycle.enrollPerson(person);
    }


    public synchronized boolean removeEntry(LessonCycle lessonCycle) {
        boolean stateChange = allLessonCycles.remove(lessonCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }

    public synchronized boolean addEntry(LessonCycle lessonCycle) {
        boolean stateChange = allLessonCycles.add(lessonCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }
    public synchronized boolean removeLessonFromCycle(CombinedCycleSubSpan combinedCycleSubSpan, LessonCycle lessonCycle) {
        boolean stateChange = lessonCycle.removeLesson(combinedCycleSubSpan);
        if (stateChange) {
            currentSnapshot = null;
            AcademicSubject academicSubject = lessonCycle.getCourse().getCurriculum().academicSubject();
            exclusionCache.remove(academicSubject);
        }
        return stateChange;
    }

    public synchronized boolean addLessonToCycle(CombinedCycleSubSpan combinedCycleSubSpan, LessonCycle lessonCycle) {
        boolean stateChange = lessonCycle.addLesson(combinedCycleSubSpan);
        if (stateChange) {
            currentSnapshot = null;
            AcademicSubject academicSubject = lessonCycle.getCourse().getCurriculum().academicSubject();
            exclusionCache.remove(academicSubject);
        }
        return stateChange;
    }



    private void addTimetablePeriodToCache(CycleSubSpan period, LessonCycle lessonCycle, HashMap<AcademicSubject, Map<CycleSubSpan, Set<LessonCycle>>> exclusionCache) {
        AcademicSubject subject = lessonCycle.getSubject();
        if (!exclusionCache.containsKey(subject)) exclusionCache.put(subject, new HashMap<>());
        Map<CycleSubSpan, Set<LessonCycle>> subjectExclusionCache = exclusionCache.get(subject);

        if (!subjectExclusionCache.containsKey(period)) subjectExclusionCache.put(period, new HashSet<>());

        Set<LessonCycle> excludedCycles = subjectExclusionCache.get(period);
        excludedCycles.add(lessonCycle);
    }


    public List<LessonCycle> getCyclesForPerson(Person person) {
        return stream().filter(cycle -> Filters.cycleContainsPerson(cycle, person)).toList();
    }

    public Set<CycleSubSpan> getPeriodsForPerson(Person person) {
        return getCyclesForPerson(person).stream()
                .flatMap(LessonCycle::stream)
                .collect(Collectors.toSet());
    }

    public synchronized SubjectConcurrencySnapshot getRegistrySnapshot() {
        if (currentSnapshot==null) {
            buildSnapshot();
        }

        return currentSnapshot;
    }

    private void buildSnapshot() {
        HashMap<AcademicSubject, Map<CycleSubSpan, Set<LessonCycle>>> updatedExclusionCache = new HashMap<>();
        Set<AcademicSubject> existingSubjectCaches = exclusionCache.keySet();
        for (AcademicSubject academicSubject : existingSubjectCaches) {
            updatedExclusionCache.put(academicSubject, this.exclusionCache.get(academicSubject));
        }
        Set<LessonCycle> cyclesNeedingUpdating = allLessonCycles.stream()
                .filter(lessonCycle -> !existingSubjectCaches.contains(lessonCycle.getCourse().getCurriculum().academicSubject()))
                .collect(Collectors.toSet());

        for (LessonCycle lessonCycle : cyclesNeedingUpdating
        ) {
            lessonCycle.stream().forEach(tPeriod -> this.addTimetablePeriodToCache(tPeriod, lessonCycle, updatedExclusionCache));
        }
        Set<AcademicSubject> updatedSubjects = new HashSet<>(updatedExclusionCache.keySet());
        updatedSubjects.removeAll(existingSubjectCaches);
        for (AcademicSubject updatedSubject : updatedSubjects) {
            this.exclusionCache.put(updatedSubject, updatedExclusionCache.get(updatedSubject));
        }

        currentSnapshot = new LessonCyclesSnapshot(
                new HashSet<>(allLessonCycles),
                new HashMap<>(updatedExclusionCache)
        );
    }


}
