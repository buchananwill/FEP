package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Filters;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Data.Scheduling.Models.CombinedCycleTimeSpan;
import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LessonCycleRegistry {

    private final Set<LessonCycle> allLessonCycles = new HashSet<>();

    private final HashMap<AcademicSubject, Map<CycleTimeSpan, Set<LessonCycle>>> exclusionCache = new HashMap<>();

    private LessonCyclesSnapshot currentSnapshot;

    public Set<LessonCycle> getAllLessonCycles() {
        return new HashSet<>(allLessonCycles);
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
    public synchronized boolean removeLessonFromCycle(CombinedCycleTimeSpan combinedCycleTimeSpan, LessonCycle lessonCycle) {
        boolean stateChange = lessonCycle.removeLesson(combinedCycleTimeSpan);
        if (stateChange) {
            currentSnapshot = null;
            AcademicSubject academicSubject = lessonCycle.getCourse().getCurriculum().academicSubject();
            exclusionCache.remove(academicSubject);
        }
        return stateChange;
    }

    public synchronized boolean addLessonToCycle(CombinedCycleTimeSpan combinedCycleTimeSpan, LessonCycle lessonCycle) {
        boolean stateChange = lessonCycle.addLesson(combinedCycleTimeSpan);
        if (stateChange) {
            currentSnapshot = null;
            AcademicSubject academicSubject = lessonCycle.getCourse().getCurriculum().academicSubject();
            exclusionCache.remove(academicSubject);
        }
        return stateChange;
    }



    private void addTimetablePeriodToCache(CycleTimeSpan period, LessonCycle lessonCycle, HashMap<AcademicSubject, Map<CycleTimeSpan, Set<LessonCycle>>> exclusionCache) {
        AcademicSubject subject = lessonCycle.getSubject();
        if (!exclusionCache.containsKey(subject)) exclusionCache.put(subject, new HashMap<>());
        Map<CycleTimeSpan, Set<LessonCycle>> subjectExclusionCache = exclusionCache.get(subject);

        if (!subjectExclusionCache.containsKey(period)) subjectExclusionCache.put(period, new HashSet<>());

        Set<LessonCycle> excludedCycles = subjectExclusionCache.get(period);
        excludedCycles.add(lessonCycle);
    }


    public List<LessonCycle> getCyclesForStudent(Student student) {
        return stream().filter(cycle -> Filters.cycleContainsStudent(cycle, student)).toList();
    }

    public Set<CycleTimeSpan> getPeriodsForStudent(Student student) {
        return getCyclesForStudent(student).stream()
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
        HashMap<AcademicSubject, Map<CycleTimeSpan, Set<LessonCycle>>> updatedExclusionCache = new HashMap<>();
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
