package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;

import java.util.*;
import java.util.stream.Collectors;

public class LessonCyclesSnapshot implements SubjectConcurrencySnapshot {

    private final Set<ServiceProductCycle> serviceProductCyclesSnapshot;
    private final Map<KnowledgeDomain, Map<CycleSubspan, Set<ServiceProductCycle>>> exclusionCacheSnapshot;
    private final Map<KnowledgeDomain, Map<CycleSubspanGroup, Set<ServiceProductCycle>>> lessonTimeCycleOverlapCache = new HashMap<>();

    public LessonCyclesSnapshot(
            Set<ServiceProductCycle> serviceProductCyclesSnapshot,
            HashMap<KnowledgeDomain, Map<CycleSubspan, Set<ServiceProductCycle>>> exclusionCacheSnapshot
    ) {
        this.serviceProductCyclesSnapshot = serviceProductCyclesSnapshot;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
    }

    public boolean contains(ServiceProductCycle serviceProductCycle) {
        return serviceProductCyclesSnapshot.contains(serviceProductCycle);
    }


    @Override
    public int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
        Optional<Integer> maxConcurrency = cycleSubSpanGroup.streamPeriods()
                .map(timetablePeriod -> this.getConcurrency(subject, timetablePeriod))
                .max(Comparator.naturalOrder());
        return maxConcurrency.orElse(0);
    }

@Override
    public Set<ServiceProductCycle> getCycleOverlaps(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
    Map<CycleSubspanGroup, Set<ServiceProductCycle>> subjectSpecificLessonTimeOverlaps = lessonTimeCycleOverlapCache.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(subject, cycleSubSpanGroup));
    }

    private Set<ServiceProductCycle> buildNewOverlapCache(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
        Map<CycleSubspan, Set<ServiceProductCycle>> subjectExclusionCache = exclusionCacheSnapshot.computeIfAbsent(subject, k -> new HashMap<>());

        return cycleSubSpanGroup.streamPeriods()
                .map(timetablePeriod -> subjectExclusionCache.computeIfAbsent(timetablePeriod, k-> new HashSet<>()))
                .flatMap(Set::stream)
                .collect(Collectors.toSet());

    }

    @Override
    public List<KnowledgeDomain> getAllSubjects() {
        return serviceProductCyclesSnapshot.stream()
                .map(ServiceProductCycle::getServiceProductCycleSchema)
                .map(ServiceProductCycleSchema::getServiceProductType)
                .map(ServiceProductType::getKnowledgeDomain)
                .collect(Collectors.toSet())
                .stream().toList();
    }

    @Override
    public int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan) {
        Set<KnowledgeDomainBandwidthToken> tokenSet = new HashSet<>();
        for (ServiceProductCycle lessonCycle : serviceProductCyclesSnapshot) {
            if (lessonCycle.getSubject().equals(subject)) {
                if (lessonCycle.stream().anyMatch(timetablePeriod2 -> timetablePeriod2.equals(cycleSubSpan))) {
                    tokenSet.add(lessonCycle.getKnowledgeDomainBandwidthToken());
                }
            }
        }
        return tokenSet.stream().mapToInt(KnowledgeDomainBandwidthToken::getValue).sum();
    }

}
