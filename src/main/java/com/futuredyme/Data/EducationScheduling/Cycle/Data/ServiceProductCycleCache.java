package com.futuredyme.Data.EducationScheduling.Cycle.Data;

import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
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

public class ServiceProductCycleCache {

    private final Map<ServiceProductCategory, Set<ServiceProductCycle>> allLessonCycles = new HashMap<>();

    private final HashMap<ServiceProductCategory, Map<CycleSubSpan, Set<ServiceProductCycle>>> exclusionCache = new HashMap<>();

    private LessonCyclesSnapshot currentSnapshot;

    public Set<ServiceProductCycle> getAllLessonCycles() {
        return new HashSet<>(allLessonCycles.values().stream().flatMap(Set::stream).toList());
    }

    public Stream<ServiceProductCycle> stream(){
        return getAllLessonCycles().stream();
    }

    public synchronized void enrollPersonInCycle(Person person, ServiceProductCycle serviceProductCycle) {
        serviceProductCycle.getEnrolledPersons().add(person);
    }

    public synchronized void unEnrollPersonFromCycle(Person person, ServiceProductCycle serviceProductCycle) {
        serviceProductCycle.getEnrolledPersons().remove(person);
    }


    public synchronized boolean removeEntry(@NotNull ServiceProductCycle serviceProductCycle) {
        Set<ServiceProductCycle> serviceProductCycles = this.allLessonCycles.get(serviceProductCycle.getSubject());
        boolean stateChange = serviceProductCycles !=null && serviceProductCycles.remove(serviceProductCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }

    public synchronized boolean addEntry(@NotNull ServiceProductCycle serviceProductCycle) {
        ServiceProductCategory subject = serviceProductCycle.getSubject();
        Set<ServiceProductCycle> serviceProductCycles = subject !=null ? allLessonCycles.computeIfAbsent(subject, k-> new HashSet<>()) : null;
        boolean stateChange = serviceProductCycles != null && serviceProductCycles.add(serviceProductCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }
    public synchronized boolean removeLessonFromCycle(CombinedCycleSubSpan combinedCycleSubSpan, ServiceProductCycle serviceProductCycle) {
        boolean stateChange = serviceProductCycle.removeLesson(combinedCycleSubSpan);
        if (stateChange) {
            currentSnapshot = null;
            ServiceProductCategory serviceProductCategory = serviceProductCycle.getCourse().getServiceProductType().getProductCategory();
            exclusionCache.remove(serviceProductCategory);
        }
        return stateChange;
    }

    public synchronized boolean addLessonToCycle(CombinedCycleSubSpan combinedCycleSubSpan, ServiceProductCycle serviceProductCycle) {
        boolean stateChange = serviceProductCycle.addLesson(combinedCycleSubSpan);
        if (stateChange) {
            currentSnapshot = null;
            ServiceProductCategory serviceProductCategory = serviceProductCycle.getCourse().getServiceProductType().getProductCategory();
            exclusionCache.remove(serviceProductCategory);
        }
        return stateChange;
    }



    private void addTimetablePeriodToCache(CycleSubSpan period, ServiceProductCycle serviceProductCycle, HashMap<ServiceProductCategory, Map<CycleSubSpan, Set<ServiceProductCycle>>> exclusionCache) {
        ServiceProductCategory subject = serviceProductCycle.getSubject();
        if (!exclusionCache.containsKey(subject)) exclusionCache.put(subject, new HashMap<>());
        Map<CycleSubSpan, Set<ServiceProductCycle>> subjectExclusionCache = exclusionCache.get(subject);

        if (!subjectExclusionCache.containsKey(period)) subjectExclusionCache.put(period, new HashSet<>());

        Set<ServiceProductCycle> excludedCycles = subjectExclusionCache.get(period);
        excludedCycles.add(serviceProductCycle);
    }


    public List<ServiceProductCycle> getCyclesForPerson(Person person) {
        return stream().filter(cycle -> Filters.cycleContainsPerson(cycle, person)).toList();
    }

    public Set<CycleSubSpan> getPeriodsForPerson(Person person) {
        return getCyclesForPerson(person).stream()
                .flatMap(ServiceProductCycle::stream)
                .collect(Collectors.toSet());
    }

    public synchronized SubjectConcurrencySnapshot getRegistrySnapshot() {
        if (currentSnapshot==null) {
            buildSnapshot();
        }

        return currentSnapshot;
    }

    private void buildSnapshot() {
        HashMap<ServiceProductCategory, Map<CycleSubSpan, Set<ServiceProductCycle>>> updatedExclusionCache = new HashMap<>();
        Set<ServiceProductCategory> existingSubjectCaches = exclusionCache.keySet();
        for (ServiceProductCategory serviceProductCategory : existingSubjectCaches) {
            updatedExclusionCache.put(serviceProductCategory, this.exclusionCache.get(serviceProductCategory));
        }
        Set<ServiceProductCycle> cyclesNeedingUpdating = getAllLessonCycles().stream()
                .filter(lessonCycle -> !existingSubjectCaches.contains(lessonCycle.getSubject()))
                .collect(Collectors.toSet());

        for (ServiceProductCycle serviceProductCycle : cyclesNeedingUpdating
        ) {
            serviceProductCycle.stream().forEach(tPeriod -> this.addTimetablePeriodToCache(tPeriod, serviceProductCycle, updatedExclusionCache));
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
