package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkConcurrencySnapshot;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;

import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspan;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WorkProjectSeriesCache implements SchedulingWorkProjectSeriesCache {

    private final Map<KnowledgeDomain, Set<WorkProjectSeries>> knowledgeDomainWorkProjectSeriesMap = new HashMap<>();

    private final HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCache = new HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>>();

    private WorkProjectSeriesCacheSnapshot currentSnapshot = null;

    public WorkProjectSeriesCache() {
    }

    @Override
    public void addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        KnowledgeDomain subject = workProjectSeries.getKnowledgeDomain();
        Set<WorkProjectSeries> workProjectSeriesSet = subject !=null ? knowledgeDomainWorkProjectSeriesMap.computeIfAbsent(subject, k-> new HashSet<>()) : null;
        boolean stateChange = workProjectSeriesSet != null && workProjectSeriesSet.add(workProjectSeries);
        if (stateChange) {
            currentSnapshot = null;
        };
    }

    @Override
    public void removeCycleSubspanGroupFromSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.removeWorkTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            KnowledgeDomain knowledgeDomain = workProjectSeries.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeDomain();
            exclusionCache.remove(knowledgeDomain);
        }
    }

    @Override
    public boolean addCycleSubspanGroupToSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.addTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            currentSnapshot = null;
            KnowledgeDomain knowledgeDomain = workProjectSeries.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeDomain();
            exclusionCache.remove(knowledgeDomain);
        }
        return stateChange;
    }

    @Override
    public Stream<WorkProjectSeries> stream(){
        return getWorkProjectSeriesSet().stream();
    }

    @Override
    public Set<WorkProjectSeries> getWorkProjectSeriesSet() {
        return new HashSet<>(knowledgeDomainWorkProjectSeriesMap.values().stream().flatMap(Set::stream).toList());
    }

    @Override
    public synchronized WorkConcurrencySnapshot getSnapshot() {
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

        currentSnapshot = new WorkProjectSeriesCacheSnapshot(
                new HashSet<>(getWorkProjectSeriesSet()),
                Collections.unmodifiableMap(knowledgeDomainWorkProjectSeriesMap), new HashMap<>(updatedExclusionCache)
        );
    }

    private void addTimetablePeriodToCache(CycleSubspan period, WorkProjectSeries workProjectSeries, HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCache) {
        KnowledgeDomain subject = workProjectSeries.getKnowledgeDomain();
        if (!exclusionCache.containsKey(subject)) exclusionCache.put(subject, new HashMap<>());
        Map<CycleSubspan, Set<WorkProjectSeries>> subjectExclusionCache = exclusionCache.get(subject);

        if (!subjectExclusionCache.containsKey(period)) subjectExclusionCache.put(period, new HashSet<>());

        Set<WorkProjectSeries> excludedCycles = subjectExclusionCache.get(period);
        excludedCycles.add(workProjectSeries);
    }


}
