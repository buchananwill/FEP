package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.DomainData.EducationScheduling.Filters;

import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ServiceProductCycleCache {

    private final Map<KnowledgeDomain, Set<ServiceProductSeries>> allLessonCycles = new HashMap<>();

    private final HashMap<KnowledgeDomain, Map<CycleSubspan, Set<ServiceProductSeries>>> exclusionCache = new HashMap<KnowledgeDomain, Map<CycleSubspan, Set<ServiceProductSeries>>>();

    private LessonCyclesSnapshot currentSnapshot;

    public Set<ServiceProductSeries> getAllLessonCycles() {
        return new HashSet<>(allLessonCycles.values().stream().flatMap(Set::stream).toList());
    }

    public Stream<ServiceProductSeries> stream(){
        return getAllLessonCycles().stream();
    }

    public synchronized void enrollPersonInCycle(UserPartyRole serviceUser, ServiceProductSeries serviceProductSeries) {
        serviceProductSeries.addServiceUser(serviceUser);

    }


    public synchronized boolean addEntry(@NotNull ServiceProductSeries serviceProductSeries) {
        KnowledgeDomain subject = serviceProductSeries.getSubject();
        Set<ServiceProductSeries> serviceProductSeriesSet = subject !=null ? allLessonCycles.computeIfAbsent(subject, k-> new HashSet<>()) : null;
        boolean stateChange = serviceProductSeriesSet != null && serviceProductSeriesSet.add(serviceProductSeries);
        if (stateChange) currentSnapshot = null;
        return stateChange;
    }
    public synchronized boolean removeLessonFromCycle(CycleSubspanGroup cycleSubSpanGroup, ServiceProductSeries serviceProductSeries) {
        boolean stateChange = serviceProductSeries.removeProduct(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            KnowledgeDomain knowledgeDomain = serviceProductSeries.getServiceProductCycleSchema().getServiceProductType().getKnowledgeDomain();
            exclusionCache.remove(knowledgeDomain);
        }
        return stateChange;
    }

    public synchronized boolean addLessonToCycle(CycleSubspanGroup cycleSubSpanGroup, ServiceProductSeries serviceProductSeries) {
        boolean stateChange = serviceProductSeries.addProduct(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            KnowledgeDomain knowledgeDomain = serviceProductSeries.getServiceProductCycleSchema().getServiceProductType().getKnowledgeDomain();
            exclusionCache.remove(knowledgeDomain);
        }
        return stateChange;
    }



    private void addTimetablePeriodToCache(CycleSubspan period, ServiceProductSeries serviceProductSeries, HashMap<KnowledgeDomain, Map<CycleSubspan, Set<ServiceProductSeries>>> exclusionCache) {
        KnowledgeDomain subject = serviceProductSeries.getSubject();
        if (!exclusionCache.containsKey(subject)) exclusionCache.put(subject, new HashMap<>());
        Map<CycleSubspan, Set<ServiceProductSeries>> subjectExclusionCache = exclusionCache.get(subject);

        if (!subjectExclusionCache.containsKey(period)) subjectExclusionCache.put(period, new HashSet<>());

        Set<ServiceProductSeries> excludedCycles = subjectExclusionCache.get(period);
        excludedCycles.add(serviceProductSeries);
    }


    public List<ServiceProductSeries> getCyclesForPerson(Person person) {
        return stream().filter(cycle -> Filters.cycleContainsPerson(cycle, person)).toList();
    }

    public Set<CycleSubspan> getPeriodsForPerson(Person person) {
        return getCyclesForPerson(person).stream()
                .flatMap(ServiceProductSeries::stream)
                .collect(Collectors.toSet());
    }

    public synchronized SubjectConcurrencySnapshot getRegistrySnapshot() {
        if (currentSnapshot==null) {
            buildSnapshot();
        }

        return currentSnapshot;
    }

    private void buildSnapshot() {
        HashMap<KnowledgeDomain, Map<CycleSubspan, Set<ServiceProductSeries>>> updatedExclusionCache = new HashMap<>();
        Set<KnowledgeDomain> existingSubjectCaches = exclusionCache.keySet();
        for (KnowledgeDomain knowledgeDomain : existingSubjectCaches) {
            updatedExclusionCache.put(knowledgeDomain, this.exclusionCache.get(knowledgeDomain));
        }
        Set<ServiceProductSeries> cyclesNeedingUpdating = getAllLessonCycles().stream()
                .filter(lessonCycle -> !existingSubjectCaches.contains(lessonCycle.getSubject()))
                .collect(Collectors.toSet());

        for (ServiceProductSeries serviceProductSeries : cyclesNeedingUpdating
        ) {
            serviceProductSeries.stream().forEach(tPeriod -> this.addTimetablePeriodToCache(tPeriod, serviceProductSeries, updatedExclusionCache));
        }
        Set<KnowledgeDomain> updatedSubjects = new HashSet<>(updatedExclusionCache.keySet());
        updatedSubjects.removeAll(existingSubjectCaches);
        for (KnowledgeDomain updatedSubject : updatedSubjects) {
            this.exclusionCache.put(updatedSubject, updatedExclusionCache.get(updatedSubject));
        }

        currentSnapshot = new LessonCyclesSnapshot(
                new HashSet<>(getAllLessonCycles()),
                new HashMap<>(updatedExclusionCache)
        );
    }


}
