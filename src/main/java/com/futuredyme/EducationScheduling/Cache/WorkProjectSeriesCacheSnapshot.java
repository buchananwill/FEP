package com.futuredyme.EducationScheduling.Cache;

import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.AllocationCostFunctions.WorkTaskTypeConcurrencyLimitFunction;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces.WorkConcurrencySnapshot;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspan;

import java.util.*;
import java.util.stream.Collectors;

public class WorkProjectSeriesCacheSnapshot implements WorkConcurrencySnapshot {

    private final Set<WorkProjectSeries> workProjectSeriesSnapshot;

    private final Map<KnowledgeDomain, Set<WorkProjectSeries>> knowledgeDomainSetMap;
    private final Map<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot;
    private final Map<KnowledgeDomain, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> lessonTimeCycleOverlapCache = new HashMap<>();

    private final Map<KnowledgeDomain, Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>>> concurrencyLimitTriMap = new HashMap<>();

    @Override
    public WorkTaskTypeConcurrencyLimitFunction getWorkTaskTypeConcurrencyLimitFunction(KnowledgeDomain knowledgeDomain, int limit, int bandwidth) {
        Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>> knowledgeDomainMapValue = getKnowledgeDomainMapValue(concurrencyLimitTriMap, knowledgeDomain);
        Map<Integer, WorkTaskTypeConcurrencyLimitFunction> limitMapValue = getLimitMapValue(knowledgeDomainMapValue, limit);
        return getBandwidthValue(limitMapValue, knowledgeDomain, limit, bandwidth);
    }

    private Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>> getKnowledgeDomainMapValue(Map<KnowledgeDomain, Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>>> concurrencyLimitTriMap, KnowledgeDomain knowledgeDomain) {
        return concurrencyLimitTriMap.computeIfAbsent(knowledgeDomain, k -> new HashMap<>());
    }

    private Map<Integer, WorkTaskTypeConcurrencyLimitFunction> getLimitMapValue(Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>> limitMap, int limit) {
        return limitMap.computeIfAbsent(limit, k -> new HashMap<>());
    }

    private WorkTaskTypeConcurrencyLimitFunction getBandwidthValue(Map<Integer, WorkTaskTypeConcurrencyLimitFunction> bandwidthMap, KnowledgeDomain knowledgeDomain, int limit, int bandwidth) {
        return bandwidthMap.computeIfAbsent(bandwidth, k -> new WorkTaskTypeConcurrencyLimitFunction(this, knowledgeDomain, limit, bandwidth));
    }



    public WorkProjectSeriesCacheSnapshot(
            Set<WorkProjectSeries> workProjectSeriesSnapshot,
            Map<KnowledgeDomain, Set<WorkProjectSeries>> knowledgeDomainSetMap, HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot
    ) {
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.knowledgeDomainSetMap = knowledgeDomainSetMap;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
    }

    public boolean contains(WorkProjectSeries workProjectSeries) {
        return workProjectSeriesSnapshot.contains(workProjectSeries);
    }


    @Override
    public int getPeakConcurrencyAcrossCycleSubspanGroup(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
        Optional<Integer> maxConcurrency = cycleSubSpanGroup.streamPeriods()
                .map(timetablePeriod -> this.getConcurrency(subject, timetablePeriod))
                .max(Comparator.naturalOrder());
        return maxConcurrency.orElse(0);
    }

@Override
    public Set<WorkProjectSeries> getCycleOverlaps(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
    Map<CycleSubspanGroup, Set<WorkProjectSeries>> subjectSpecificLessonTimeOverlaps = lessonTimeCycleOverlapCache.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(subject, cycleSubSpanGroup));
    }

    private Set<WorkProjectSeries> buildNewOverlapCache(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
        Map<CycleSubspan, Set<WorkProjectSeries>> subjectExclusionCache = exclusionCacheSnapshot.computeIfAbsent(subject, k -> new HashMap<>());
        Set<CycleSubspan> cycleSubSpans = cycleSubSpanGroup.getCycleSubSpans();
        Set<WorkProjectSeries> set = new HashSet<>();
        for (CycleSubspan cycleSubspan : cycleSubSpans) {
            Set<WorkProjectSeries> workProjectSeries = subjectExclusionCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
            set.addAll(workProjectSeries);
        }
        return set;

    }

    @Override
    public List<KnowledgeDomain> getAllSubjects() {
        return workProjectSeriesSnapshot.stream()
                .map(WorkProjectSeries::getServiceProductCycleSchema)
                .map(WorkProjectSeriesSchema::getWorkTaskType)
                .map(WorkTaskType::getKnowledgeDomain)
                .collect(Collectors.toSet())
                .stream().toList();
    }



    @Override
    public int getConcurrency(KnowledgeDomain knowledgeDomain, CycleSubspan cycleSubSpan) {
        Set<WorkTaskTypeBandwidthToken> tokenSet = new HashSet<>();
        Set<WorkProjectSeries> workProjectSeriesSet = getWorkProjectSeriesSet(knowledgeDomain);
        for (WorkProjectSeries lessonCycle : workProjectSeriesSet) {

                if (lessonCycle.getCycleSubspansCache().contains(cycleSubSpan)) {
                    tokenSet.add(lessonCycle.getWorkTaskTypeBandwidthToken());
                }
        }
        return tokenSet.stream().mapToInt(WorkTaskTypeBandwidthToken::getValue).sum();
    }

    private Set<WorkProjectSeries> getWorkProjectSeriesSet(KnowledgeDomain knowledgeDomain) {
        return knowledgeDomainSetMap.get(knowledgeDomain);
    }

}
