package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions.SubjectConcurrencyLimitFunction;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Time.CycleSubspan;

import java.util.*;
import java.util.stream.Collectors;

public class LessonCyclesSnapshot implements SubjectConcurrencySnapshot {

    private final Set<WorkProjectSeries> workProjectSeriessSnapshot;

    private final Map<KnowledgeDomain, Set<WorkProjectSeries>> knowledgeDomainSetMap;
    private final Map<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot;
    private final Map<KnowledgeDomain, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> lessonTimeCycleOverlapCache = new HashMap<>();

    private final Map<KnowledgeDomain, Map<Integer, Map<Integer, SubjectConcurrencyLimitFunction>>> concurrencyLimitTriMap = new HashMap<>();

    @Override
    public AllocationCostFunction getKnowledgeDomainConcurrencyLimitFunction(KnowledgeDomain knowledgeDomain, int limit, int bandwidth) {
        Map<Integer, Map<Integer, SubjectConcurrencyLimitFunction>> knowledgeDomainMapValue = getKnowledgeDomainMapValue(concurrencyLimitTriMap, knowledgeDomain);
        Map<Integer, SubjectConcurrencyLimitFunction> limitMapValue = getLimitMapValue(knowledgeDomainMapValue, limit);
        return getBandwidthValue(limitMapValue, knowledgeDomain, limit, bandwidth);
    }

    private Map<Integer, Map<Integer, SubjectConcurrencyLimitFunction>> getKnowledgeDomainMapValue(Map<KnowledgeDomain, Map<Integer, Map<Integer, SubjectConcurrencyLimitFunction>>> concurrencyLimitTriMap, KnowledgeDomain knowledgeDomain) {
        return concurrencyLimitTriMap.computeIfAbsent(knowledgeDomain, k -> new HashMap<>());
    }

    private Map<Integer, SubjectConcurrencyLimitFunction> getLimitMapValue(Map<Integer, Map<Integer, SubjectConcurrencyLimitFunction>> limitMap, int limit) {
        return limitMap.computeIfAbsent(limit, k -> new HashMap<>());
    }

    private SubjectConcurrencyLimitFunction getBandwidthValue(Map<Integer, SubjectConcurrencyLimitFunction> bandwidthMap, KnowledgeDomain knowledgeDomain, int limit, int bandwidth) {
        return bandwidthMap.computeIfAbsent(bandwidth, k -> new SubjectConcurrencyLimitFunction(this, knowledgeDomain, limit, bandwidth));
    }



    public LessonCyclesSnapshot(
            Set<WorkProjectSeries> workProjectSeriessSnapshot,
            Map<KnowledgeDomain, Set<WorkProjectSeries>> knowledgeDomainSetMap, HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot
    ) {
        this.workProjectSeriessSnapshot = workProjectSeriessSnapshot;
        this.knowledgeDomainSetMap = knowledgeDomainSetMap;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
    }

    public boolean contains(WorkProjectSeries workProjectSeries) {
        return workProjectSeriessSnapshot.contains(workProjectSeries);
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

        return cycleSubSpanGroup.streamPeriods()
                .map(timetablePeriod -> subjectExclusionCache.computeIfAbsent(timetablePeriod, k-> new HashSet<>()))
                .flatMap(Set::stream)
                .collect(Collectors.toSet());

    }

    @Override
    public List<KnowledgeDomain> getAllSubjects() {
        return workProjectSeriessSnapshot.stream()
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
                    tokenSet.add(lessonCycle.getKnowledgeDomainBandwidthToken());
                }
        }
        return tokenSet.stream().mapToInt(WorkTaskTypeBandwidthToken::getValue).sum();
    }

    private Set<WorkProjectSeries> getWorkProjectSeriesSet(KnowledgeDomain knowledgeDomain) {
        return knowledgeDomainSetMap.get(knowledgeDomain);
    }

}
