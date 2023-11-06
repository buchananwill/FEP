package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;

import java.util.*;
import java.util.stream.Collectors;

public class LessonCyclesSnapshot implements SubjectConcurrencySnapshot {

    private final Set<ServiceProductCycle> serviceProductCyclesSnapshot;
    private final Map<ServiceProductCategory, Map<CycleSubSpan, Set<ServiceProductCycle>>> exclusionCacheSnapshot;
    private final Map<ServiceProductCategory, Map<CombinedCycleSubSpan, Set<ServiceProductCycle>>> lessonTimeCycleOverlapCache = new HashMap<>();

    public LessonCyclesSnapshot(
            Set<ServiceProductCycle> serviceProductCyclesSnapshot,
            HashMap<ServiceProductCategory, Map<CycleSubSpan, Set<ServiceProductCycle>>> exclusionCacheSnapshot
    ) {
        this.serviceProductCyclesSnapshot = serviceProductCyclesSnapshot;
        this.exclusionCacheSnapshot = exclusionCacheSnapshot;
    }

    public boolean contains(ServiceProductCycle serviceProductCycle) {
        return serviceProductCyclesSnapshot.contains(serviceProductCycle);
    }


    @Override
    public int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan) {
        Optional<Integer> maxConcurrency = combinedCycleSubSpan.streamPeriods()
                .map(timetablePeriod -> this.getConcurrency(subject, timetablePeriod))
                .max(Comparator.naturalOrder());
        return maxConcurrency.orElse(0);
    }

@Override
    public Set<ServiceProductCycle> getCycleOverlaps(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan) {
    Map<CombinedCycleSubSpan, Set<ServiceProductCycle>> subjectSpecificLessonTimeOverlaps = lessonTimeCycleOverlapCache.computeIfAbsent(subject, k -> new HashMap<>());
    return subjectSpecificLessonTimeOverlaps.computeIfAbsent(combinedCycleSubSpan, k -> this.buildNewOverlapCache(subject, combinedCycleSubSpan));
    }

    private Set<ServiceProductCycle> buildNewOverlapCache(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan) {
        Map<CycleSubSpan, Set<ServiceProductCycle>> subjectExclusionCache = exclusionCacheSnapshot.computeIfAbsent(subject, k -> new HashMap<>());

        return combinedCycleSubSpan.streamPeriods()
                .map(timetablePeriod -> subjectExclusionCache.computeIfAbsent(timetablePeriod, k-> new HashSet<>()))
                .flatMap(Set::stream)
                .collect(Collectors.toSet());

    }

    @Override
    public List<ServiceProductCategory> getAllSubjects() {
        return serviceProductCyclesSnapshot.stream()
                .map(ServiceProductCycle::getCourse)
                .map(ServiceProductCycleSchema::getServiceProductType)
                .map(ServiceProductType::getProductCategory)
                .collect(Collectors.toSet())
                .stream().toList();
    }

    @Override
    public int getConcurrency(ServiceProductCategory subject, CycleSubSpan cycleSubSpan) {
        Set<CategoryBandwidthToken> tokenSet = new HashSet<>();
        for (ServiceProductCycle lessonCycle : serviceProductCyclesSnapshot) {
            if (lessonCycle.getSubject().equals(subject)) {
                if (lessonCycle.stream().anyMatch(timetablePeriod2 -> timetablePeriod2.equals(cycleSubSpan))) {
                    tokenSet.add(lessonCycle.getCategoryBandwidthToken());
                }
            }
        }
        return tokenSet.stream().mapToInt(CategoryBandwidthToken::getValue).sum();
    }

}
