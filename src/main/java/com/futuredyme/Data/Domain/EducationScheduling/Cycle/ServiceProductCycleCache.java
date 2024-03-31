package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.Filters;

import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ServiceProductCycleCache {

    private final Map<KnowledgeDomain, Set<WorkProjectSeries>> knowledgeDomainWorkProjectSeriesMap = new HashMap<>();

    private final HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCache = new HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>>();

    private LessonCyclesSnapshot currentSnapshot = null;

    public Set<WorkProjectSeries> getWorkProjectSeriesSet() {
        return new HashSet<>(knowledgeDomainWorkProjectSeriesMap.values().stream().flatMap(Set::stream).toList());
    }

    public Stream<WorkProjectSeries> stream(){
        return getWorkProjectSeriesSet().stream();
    }

    public synchronized void enrollPersonInCycle(UserRole serviceUser, WorkProjectSeries workProjectSeries) {
        workProjectSeries.addServiceUser(serviceUser);

    }


    public synchronized boolean addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        KnowledgeDomain subject = workProjectSeries.getKnowledgeDomain();
        Set<WorkProjectSeries> workProjectSeriesSet = subject !=null ? knowledgeDomainWorkProjectSeriesMap.computeIfAbsent(subject, k-> new HashSet<>()) : null;
        boolean stateChange = workProjectSeriesSet != null && workProjectSeriesSet.add(workProjectSeries);
        if (stateChange) {
            currentSnapshot = null;
        };
        return stateChange;
    }
    public synchronized boolean removeLessonFromCycle(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.removeWorkTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            KnowledgeDomain knowledgeDomain = workProjectSeries.getServiceProductCycleSchema().getWorkTaskType().getKnowledgeDomain();
            exclusionCache.remove(knowledgeDomain);
        }
        return stateChange;
    }

    public synchronized boolean addLessonToCycle(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.addTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            KnowledgeDomain knowledgeDomain = workProjectSeries.getServiceProductCycleSchema().getWorkTaskType().getKnowledgeDomain();
            exclusionCache.remove(knowledgeDomain);
        }
        return stateChange;
    }



    private void addTimetablePeriodToCache(CycleSubspan period, WorkProjectSeries workProjectSeries, HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCache) {
        KnowledgeDomain subject = workProjectSeries.getKnowledgeDomain();
        if (!exclusionCache.containsKey(subject)) exclusionCache.put(subject, new HashMap<>());
        Map<CycleSubspan, Set<WorkProjectSeries>> subjectExclusionCache = exclusionCache.get(subject);

        if (!subjectExclusionCache.containsKey(period)) subjectExclusionCache.put(period, new HashSet<>());

        Set<WorkProjectSeries> excludedCycles = subjectExclusionCache.get(period);
        excludedCycles.add(workProjectSeries);
    }


    public List<WorkProjectSeries> getCyclesForPerson(Person person) {
        return stream().filter(cycle -> Filters.cycleContainsPerson(cycle, person)).toList();
    }

    public Set<CycleSubspan> getPeriodsForPerson(Person person) {
        return getCyclesForPerson(person).stream()
                .flatMap(WorkProjectSeries::stream)
                .collect(Collectors.toSet());
    }

    public synchronized SubjectConcurrencySnapshot getRegistrySnapshot() {
        if (currentSnapshot==null) {
            buildSnapshot();
        }

        return currentSnapshot;
    }

    private void buildSnapshot() {
        HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> updatedExclusionCache = new HashMap<>();
        Set<KnowledgeDomain> existingSubjectCaches = exclusionCache.keySet();
        for (KnowledgeDomain knowledgeDomain : existingSubjectCaches) {
            updatedExclusionCache.put(knowledgeDomain, this.exclusionCache.get(knowledgeDomain));
        }
        Set<WorkProjectSeries> cyclesNeedingUpdating = getWorkProjectSeriesSet().stream()
                .filter(lessonCycle -> !existingSubjectCaches.contains(lessonCycle.getKnowledgeDomain()))
                .collect(Collectors.toSet());

        for (WorkProjectSeries workProjectSeries : cyclesNeedingUpdating
        ) {
            workProjectSeries.stream().forEach(tPeriod -> this.addTimetablePeriodToCache(tPeriod, workProjectSeries, updatedExclusionCache));
        }
        Set<KnowledgeDomain> updatedSubjects = new HashSet<>(updatedExclusionCache.keySet());
        updatedSubjects.removeAll(existingSubjectCaches);
        for (KnowledgeDomain updatedSubject : updatedSubjects) {
            this.exclusionCache.put(updatedSubject, updatedExclusionCache.get(updatedSubject));
        }

        currentSnapshot = new LessonCyclesSnapshot(
                new HashSet<>(getWorkProjectSeriesSet()),
                Collections.unmodifiableMap(knowledgeDomainWorkProjectSeriesMap), new HashMap<>(updatedExclusionCache)
        );
    }


}
