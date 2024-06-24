package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions.WorkTaskTypeConcurrencyLimitFunction;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkTaskTypeConcurrencySnapshot;

import java.util.*;

public class WorkTaskTypeClassificationConcurrencySnapshot implements WorkTaskTypeConcurrencySnapshot {

    private final Set<WorkProjectSeries> workProjectSeriesSnapshot;

    private final Map<WorkTaskTypeBandwidthClassification, Set<WorkProjectSeries>> knowledgeDomainSetMap;
    private final Map<WorkTaskTypeBandwidthClassification, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot;
    private final Map<WorkTaskTypeBandwidthClassification, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> lessonTimeCycleOverlapCache = new HashMap<>();
private final WorkTaskTypeGraphBasedCache workTaskTypeGraphBasedCache;

    private final Map<WorkTaskTypeBandwidthClassification, Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>>> concurrencyLimitTriMap = new HashMap<>();

    public WorkTaskTypeClassificationConcurrencySnapshot(
            Set<WorkProjectSeries> workProjectSeriesSnapshot,
            Map<WorkTaskTypeBandwidthClassification, Set<WorkProjectSeries>> knowledgeDomainSetMap, HashMap<WorkTaskTypeBandwidthClassification, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot,
            WorkTaskTypeGraphBasedCache workTaskTypeGraphBasedCache
    ) {
        this.workProjectSeriesSnapshot = workProjectSeriesSnapshot;
        this.knowledgeDomainSetMap = knowledgeDomainSetMap;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
        this.workTaskTypeGraphBasedCache = workTaskTypeGraphBasedCache;
    }

    @Override
    public WorkTaskTypeConcurrencyLimitFunction getWorkTaskTypeConcurrencyLimitFunction(WorkTaskType workTaskType, int limit, int bandwidth) {
        Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>> knowledgeDomainMapValue = getWorkTaskTypeBandwidthClassificationMapValue(concurrencyLimitTriMap, workTaskTypeGraphBasedCache.getClassification(workTaskType));
        Map<Integer, WorkTaskTypeConcurrencyLimitFunction> limitMapValue = getLimitMapValue(knowledgeDomainMapValue, limit);
        return getBandwidthValue(limitMapValue, workTaskType, limit, bandwidth);
    }

    private Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>> getWorkTaskTypeBandwidthClassificationMapValue(Map<WorkTaskTypeBandwidthClassification, Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>>> concurrencyLimitTriMap, WorkTaskTypeBandwidthClassification classification) {
        return concurrencyLimitTriMap.computeIfAbsent(classification, k -> new HashMap<>());
    }

    private Map<Integer, WorkTaskTypeConcurrencyLimitFunction> getLimitMapValue(Map<Integer, Map<Integer, WorkTaskTypeConcurrencyLimitFunction>> limitMap, int limit) {
        return limitMap.computeIfAbsent(limit, k -> new HashMap<>());
    }

    private WorkTaskTypeConcurrencyLimitFunction getBandwidthValue(Map<Integer, WorkTaskTypeConcurrencyLimitFunction> bandwidthMap, WorkTaskType workTaskType, int limit, int bandwidth) {
        return bandwidthMap.computeIfAbsent(bandwidth, k -> new WorkTaskTypeConcurrencyLimitFunction(this, workTaskType, limit, bandwidth));
    }

    @Override
    public int getPeakConcurrencyAcrossCycleSubspanGroup(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup) {
        Optional<Integer> maxConcurrency = cycleSubSpanGroup.streamPeriods()
                .map(timetablePeriod -> this.getConcurrency(workTaskType, timetablePeriod))
                .max(Comparator.naturalOrder());
        return maxConcurrency.orElse(0);
    }

    @Override
    public int getConcurrency(WorkTaskType workTaskType, CycleSubspan cycleSubSpan) {
        Set<WorkTaskTypeBandwidthToken> tokenSet = new HashSet<>();
        Set<WorkProjectSeries> workProjectSeriesSet = getWorkProjectSeriesSet(workTaskType);
        for (WorkProjectSeries lessonCycle : workProjectSeriesSet) {

            if (lessonCycle.getCycleSubspansCache().contains(cycleSubSpan)) {
                tokenSet.add(lessonCycle.getWorkTaskTypeBandwidthToken());
            }
        }
        return tokenSet.stream().mapToInt(WorkTaskTypeBandwidthToken::getValue).sum();
    }

    @Override
    public Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup) {
        return Set.of();
    }

    @Override
    public Set<WorkTaskTypeBandwidthClassification> getAllClassifications() {
        return workTaskTypeGraphBasedCache.getAllClassifications();
    }


    public boolean contains(WorkProjectSeries workProjectSeries) {
        return workProjectSeriesSnapshot.contains(workProjectSeries);
    }

    public Set<WorkProjectSeries> getCycleOverlaps(WorkTaskTypeBandwidthClassification subject, CycleSubspanGroup cycleSubSpanGroup) {
    Map<CycleSubspanGroup, Set<WorkProjectSeries>> subjectSpecificLessonTimeOverlaps = lessonTimeCycleOverlapCache.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(subject, cycleSubSpanGroup));
    }

    private Set<WorkProjectSeries> buildNewOverlapCache(WorkTaskTypeBandwidthClassification subject, CycleSubspanGroup cycleSubSpanGroup) {
        Map<CycleSubspan, Set<WorkProjectSeries>> subjectExclusionCache = exclusionCacheSnapshot.computeIfAbsent(subject, k -> new HashMap<>());
        Set<CycleSubspan> cycleSubSpans = cycleSubSpanGroup.getCycleSubSpans();
        Set<WorkProjectSeries> set = new HashSet<>();
        for (CycleSubspan cycleSubspan : cycleSubSpans) {
            Set<WorkProjectSeries> workProjectSeries = subjectExclusionCache.computeIfAbsent(cycleSubspan, k -> new HashSet<>());
            set.addAll(workProjectSeries);
        }
        return set;

    }






    private Set<WorkProjectSeries> getWorkProjectSeriesSet(WorkTaskType workTaskType) {
        return knowledgeDomainSetMap.get(workTaskTypeGraphBasedCache.getClassification(workTaskType));
    }

}
