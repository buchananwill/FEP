package com.futuredyme.Data.EducationScheduling.Cycle.Data;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.LessonCyclesSnapshot;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectConcurrencySnapshot;
import com.futuredyme.Data.EducationScheduling.Filters;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ServiceProductCycleCache {

    private final Map<ServiceProductCategory, Set<ServiceProductCycle>> allLessonCycles = new HashMap<>();

    private final HashMap<ServiceProductType, Map<CycleSubspan, Set<ServiceProductCycle>>> exclusionCache = new HashMap<ServiceProductType, Map<CycleSubspan, Set<ServiceProductCycle>>>();

    private LessonCyclesSnapshot currentSnapshot;

    public Set<ServiceProductCycle> getAllLessonCycles() {
        return new HashSet<>(allLessonCycles.values().stream().flatMap(Set::stream).toList());
    }

    public Stream<ServiceProductCycle> stream(){
        return getAllLessonCycles().stream();
    }

    public synchronized void enrollPersonInCycle(UserPartyRole serviceUser, ServiceProductCycle serviceProductCycle) {
        serviceProductCycle.addServiceUser(serviceUser);

    }

    public synchronized void unEnrollPersonFromCycle(Person person, ServiceProductCycle serviceProductCycle) {
        serviceProductCycle.getServiceUsers().remove(person);
    }


    public synchronized boolean removeEntry(@NotNull ServiceProductCycle serviceProductCycle) {
        Set<ServiceProductCycle> serviceProductCycles = this.allLessonCycles.get(serviceProductCycle.getSubject());
        boolean stateChange = serviceProductCycles !=null && serviceProductCycles.remove(serviceProductCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }

    public synchronized boolean addEntry(@NotNull ServiceProductCycle serviceProductCycle) {
        ServiceProductType subject = serviceProductCycle.getSubject();
        Set<ServiceProductCycle> serviceProductCycles = subject !=null ? allLessonCycles.computeIfAbsent(subject, k-> new HashSet<>()) : null;
        boolean stateChange = serviceProductCycles != null && serviceProductCycles.add(serviceProductCycle);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }
    public synchronized boolean removeLessonFromCycle(CycleSubspanGroup cycleSubSpanGroup, ServiceProductCycle serviceProductCycle) {
        boolean stateChange = serviceProductCycle.removeCombinedCycleSubspan(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            ServiceProductType serviceProductCategory = serviceProductCycle.getCourse().getServiceProductType().getProductCategory();
            exclusionCache.remove(serviceProductCategory);
        }
        return stateChange;
    }

    public synchronized boolean addLessonToCycle(CycleSubspanGroup cycleSubSpanGroup, ServiceProductCycle serviceProductCycle) {
        boolean stateChange = serviceProductCycle.addPart(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            ServiceProductType serviceProductCategory = serviceProductCycle.getCourse().getServiceProductType().getProductCategory();
            exclusionCache.remove(serviceProductCategory);
        }
        return stateChange;
    }



    private void addTimetablePeriodToCache(CycleSubspan period, ServiceProductCycle serviceProductCycle, HashMap<ServiceProductType, Map<CycleSubspan, Set<ServiceProductCycle>>> exclusionCache) {
        ServiceProductType subject = serviceProductCycle.getSubject();
        if (!exclusionCache.containsKey(subject)) exclusionCache.put(subject, new HashMap<>());
        Map<CycleSubspan, Set<ServiceProductCycle>> subjectExclusionCache = exclusionCache.get(subject);

        if (!subjectExclusionCache.containsKey(period)) subjectExclusionCache.put(period, new HashSet<>());

        Set<ServiceProductCycle> excludedCycles = subjectExclusionCache.get(period);
        excludedCycles.add(serviceProductCycle);
    }


    public List<ServiceProductCycle> getCyclesForPerson(Person person) {
        return stream().filter(cycle -> Filters.cycleContainsPerson(cycle, person)).toList();
    }

    public Set<CycleSubspan> getPeriodsForPerson(Person person) {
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
        HashMap<ServiceProductType, Map<CycleSubspan, Set<ServiceProductCycle>>> updatedExclusionCache = new HashMap<>();
        Set<ServiceProductType> existingSubjectCaches = exclusionCache.keySet();
        for (ServiceProductType serviceProductCategory : existingSubjectCaches) {
            updatedExclusionCache.put(serviceProductCategory, this.exclusionCache.get(serviceProductCategory));
        }
        Set<ServiceProductCycle> cyclesNeedingUpdating = getAllLessonCycles().stream()
                .filter(lessonCycle -> !existingSubjectCaches.contains(lessonCycle.getSubject()))
                .collect(Collectors.toSet());

        for (ServiceProductCycle serviceProductCycle : cyclesNeedingUpdating
        ) {
            serviceProductCycle.stream().forEach(tPeriod -> this.addTimetablePeriodToCache(tPeriod, serviceProductCycle, updatedExclusionCache));
        }
        Set<ServiceProductType> updatedSubjects = new HashSet<>(updatedExclusionCache.keySet());
        updatedSubjects.removeAll(existingSubjectCaches);
        for (ServiceProductType updatedSubject : updatedSubjects) {
            this.exclusionCache.put(updatedSubject, updatedExclusionCache.get(updatedSubject));
        }

        currentSnapshot = new LessonCyclesSnapshot(
                new HashSet<>(getAllLessonCycles()),
                new HashMap<>(updatedExclusionCache)
        );
    }


}
