package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;

import java.util.*;
import java.util.stream.Collectors;

public class LessonCyclesSnapshot implements SubjectConcurrencySnapshot {

    private final Set<ServiceProductSeries> serviceProductSeriessSnapshot;
    private final Map<KnowledgeDomain, Map<CycleSubspan, Set<ServiceProductSeries>>> exclusionCacheSnapshot;
    private final Map<KnowledgeDomain, Map<CycleSubspanGroup, Set<ServiceProductSeries>>> lessonTimeCycleOverlapCache = new HashMap<>();

    public LessonCyclesSnapshot(
            Set<ServiceProductSeries> serviceProductSeriessSnapshot,
            HashMap<KnowledgeDomain, Map<CycleSubspan, Set<ServiceProductSeries>>> exclusionCacheSnapshot
    ) {
        this.serviceProductSeriessSnapshot = serviceProductSeriessSnapshot;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
    }

    public boolean contains(ServiceProductSeries serviceProductSeries) {
        return serviceProductSeriessSnapshot.contains(serviceProductSeries);
    }


    @Override
    public int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
        Optional<Integer> maxConcurrency = cycleSubSpanGroup.streamPeriods()
                .map(timetablePeriod -> this.getConcurrency(subject, timetablePeriod))
                .max(Comparator.naturalOrder());
        return maxConcurrency.orElse(0);
    }

@Override
    public Set<ServiceProductSeries> getCycleOverlaps(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
    Map<CycleSubspanGroup, Set<ServiceProductSeries>> subjectSpecificLessonTimeOverlaps = lessonTimeCycleOverlapCache.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(cycleSubSpanGroup, k -> this.buildNewOverlapCache(subject, cycleSubSpanGroup));
    }

    private Set<ServiceProductSeries> buildNewOverlapCache(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup) {
        Map<CycleSubspan, Set<ServiceProductSeries>> subjectExclusionCache = exclusionCacheSnapshot.computeIfAbsent(subject, k -> new HashMap<>());

        return cycleSubSpanGroup.streamPeriods()
                .map(timetablePeriod -> subjectExclusionCache.computeIfAbsent(timetablePeriod, k-> new HashSet<>()))
                .flatMap(Set::stream)
                .collect(Collectors.toSet());

    }

    @Override
    public List<KnowledgeDomain> getAllSubjects() {
        return serviceProductSeriessSnapshot.stream()
                .map(ServiceProductSeries::getServiceProductCycleSchema)
                .map(ServiceProductSeriesSchema::getServiceProductType)
                .map(ServiceProductType::getKnowledgeDomain)
                .collect(Collectors.toSet())
                .stream().toList();
    }

    @Override
    public int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan) {
        Set<KnowledgeDomainBandwidthToken> tokenSet = new HashSet<>();
        for (ServiceProductSeries lessonCycle : serviceProductSeriessSnapshot) {
            if (lessonCycle.getSubject().equals(subject)) {
                if (lessonCycle.stream().anyMatch(timetablePeriod2 -> timetablePeriod2.equals(cycleSubSpan))) {
                    tokenSet.add(lessonCycle.getKnowledgeDomainBandwidthToken());
                }
            }
        }
        return tokenSet.stream().mapToInt(KnowledgeDomainBandwidthToken::getValue).sum();
    }

}
