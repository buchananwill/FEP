package com.futuredyme.Data.EducationScheduling.Cycle.Data;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.LessonCyclesSnapshot;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectConcurrencySnapshot;
import com.futuredyme.Data.EducationScheduling.Filters;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LessonCycleCache {

    private final Map<ServiceProductCategory, Set<LessonCycle>> allLessonCycles = new HashMap<>();

    private final HashMap<ServiceProductCategory, Map<CycleSubSpan, Set<LessonCycle>>> exclusionCache = new HashMap<>();

    private LessonCyclesSnapshot currentSnapshot;

    public Set<LessonCycle> getAllLessonCycles() {
        return new HashSet<>(allLessonCycles.values().stream().flatMap(Set::stream).toList());
    }

    public Stream<LessonCycle> stream(){
        return getAllLessonCycles().stream();
    }

    public synchronized void enrollPersonInCycle(Person person, LessonCycle lessonCycle) {
        lessonCycle.getEnrolledPersons().add(person);
    }

    public synchronized void unEnrollPersonFromCycle(Person person, LessonCycle lessonCycle) {
        lessonCycle.getEnrolledPersons().remove(person);
    }


    public synchronized boolean removeEntry(@NotNull LessonCycle lessonCycle) {
        Set<LessonCycle> lessonCycles = this.allLessonCycles.get(lessonCycle.getSubject());
        boolean stateChange = lessonCycles!=null && lessonCycles.remove(lessonCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }

    public synchronized boolean addEntry(@NotNull LessonCycle lessonCycle) {
        ServiceProductCategory subject = lessonCycle.getSubject();
        Set<LessonCycle> lessonCycles = subject !=null ? allLessonCycles.computeIfAbsent(subject, k-> new HashSet<>()) : null;
        boolean stateChange = lessonCycles != null && lessonCycles.add(lessonCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }
    public synchronized boolean removeLessonFromCycle(CombinedCycleSubSpan combinedCycleSubSpan, LessonCycle lessonCycle) {
        boolean stateChange = lessonCycle.removeLesson(combinedCycleSubSpan);
        if (stateChange) {
            currentSnapshot = null;
            ServiceProductCategory serviceProductCategory = lessonCycle.getCourse().getServiceProductType().getProductBasis();
            exclusionCache.remove(serviceProductCategory);
        }
        return stateChange;
    }

    public synchronized boolean addLessonToCycle(CombinedCycleSubSpan combinedCycleSubSpan, LessonCycle lessonCycle) {
        boolean stateChange = lessonCycle.addLesson(combinedCycleSubSpan);
        if (stateChange) {
            currentSnapshot = null;
            ServiceProductCategory serviceProductCategory = lessonCycle.getCourse().getServiceProductType().getProductBasis();
            exclusionCache.remove(serviceProductCategory);
        }
        return stateChange;
    }



    private void addTimetablePeriodToCache(CycleSubSpan period, LessonCycle lessonCycle, HashMap<ServiceProductCategory, Map<CycleSubSpan, Set<LessonCycle>>> exclusionCache) {
        ServiceProductCategory subject = lessonCycle.getSubject();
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
        HashMap<ServiceProductCategory, Map<CycleSubSpan, Set<LessonCycle>>> updatedExclusionCache = new HashMap<>();
        Set<ServiceProductCategory> existingSubjectCaches = exclusionCache.keySet();
        for (ServiceProductCategory serviceProductCategory : existingSubjectCaches) {
            updatedExclusionCache.put(serviceProductCategory, this.exclusionCache.get(serviceProductCategory));
        }
        Set<LessonCycle> cyclesNeedingUpdating = getAllLessonCycles().stream()
                .filter(lessonCycle -> !existingSubjectCaches.contains(lessonCycle.getSubject()))
                .collect(Collectors.toSet());

        for (LessonCycle lessonCycle : cyclesNeedingUpdating
        ) {
            lessonCycle.stream().forEach(tPeriod -> this.addTimetablePeriodToCache(tPeriod, lessonCycle, updatedExclusionCache));
        }
        Set<ServiceProductCategory> updatedSubjects = new HashSet<>(updatedExclusionCache.keySet());
        updatedSubjects.removeAll(existingSubjectCaches);
        for (ServiceProductCategory updatedSubject : updatedSubjects) {
            this.exclusionCache.put(updatedSubject, updatedExclusionCache.get(updatedSubject));
        }

        currentSnapshot = new LessonCyclesSnapshot(
                new HashSet<>(getAllLessonCycles()),
                new HashMap<>(updatedExclusionCache)
        );
    }


}
