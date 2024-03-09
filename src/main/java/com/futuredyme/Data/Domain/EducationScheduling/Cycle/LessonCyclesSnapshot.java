package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Generic.Scheduling.Series.Project.KnowledgeDomainBandwidthToken;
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
    private final Map<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot;
    private final Map<KnowledgeDomain, Map<CycleSubspanGroup, Set<WorkProjectSeries>>> lessonTimeCycleOverlapCache = new HashMap<>();

    public LessonCyclesSnapshot(
            Set<WorkProjectSeries> workProjectSeriessSnapshot,
            HashMap<KnowledgeDomain, Map<CycleSubspan, Set<WorkProjectSeries>>> exclusionCacheSnapshot
    ) {
        this.workProjectSeriessSnapshot = workProjectSeriessSnapshot;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
    }

    public boolean contains(WorkProjectSeries workProjectSeries) {
        return workProjectSeriessSnapshot.contains(workProjectSeries);
    }


    @Override
    public int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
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
    public int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan) {
        Set<KnowledgeDomainBandwidthToken> tokenSet = new HashSet<>();
        for (WorkProjectSeries lessonCycle : workProjectSeriessSnapshot) {
            if (lessonCycle.getSubject().equals(subject)) {
                if (lessonCycle.stream().anyMatch(timetablePeriod2 -> timetablePeriod2.equals(cycleSubSpan))) {
                    tokenSet.add(lessonCycle.getKnowledgeDomainBandwidthToken());
                }
            }
        }
        return tokenSet.stream().mapToInt(KnowledgeDomainBandwidthToken::getValue).sum();
    }

}
