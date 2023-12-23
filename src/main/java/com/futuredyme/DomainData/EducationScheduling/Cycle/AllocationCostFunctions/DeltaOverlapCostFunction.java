package com.futuredyme.DomainData.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.GenericData.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.DomainData.EducationScheduling.Cycle.SubjectConcurrencySnapshot;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Compiles a list of the lessonCycles that already share the same subject and at least one TimetablePeriod.
 * Compiles a second list for the same criteria with respect to a candidate lessonTime for the owning CycleFactory.
 * Returns the number of LessonCycles in the second list but not the first.
 * */
public class DeltaOverlapCostFunction extends AllocationCostFunction {

    private static final ConcurrentHashMap<Integer, Double> exponentialLookUpTable = new ConcurrentHashMap<>();

    @SchedulingLogic.Assumption("All Knowledge domains use the same scale factor.")
    private static final ConcurrentHashMap<Double, Double> scaleFactorLookUpTable = new ConcurrentHashMap<>();

    private final ServiceProductCycle serviceProductCycle;
    private final SubjectConcurrencySnapshot subjectConcurrencySnapshot;
    private final Set<ServiceProductCycle> existingExclusionCache;
    private final double scaleFactor;

    public DeltaOverlapCostFunction(ServiceProductCycle serviceProductCycle, SubjectConcurrencySnapshot subjectConcurrencySnapshot, Integer providerNumber, Double strengthFactor) {
        this.serviceProductCycle = serviceProductCycle;
        this.subjectConcurrencySnapshot = subjectConcurrencySnapshot;
        existingExclusionCache = Set.copyOf(getExistingExclusions(serviceProductCycle, subjectConcurrencySnapshot));
        this.scaleFactor = calculateScaleFactor(providerNumber, strengthFactor);

    }

    private double calculateScaleFactor(Integer providerNumber, Double universalScaleFactor) {
        Double exponential = computeOverlapExponent(providerNumber);
        return scaleFactorLookUpTable.computeIfAbsent(exponential, k -> (universalScaleFactor / (exponential - 1 )));
    }

    @NotNull
    private static Double computeOverlapExponent(Integer overlap) {
        return exponentialLookUpTable.computeIfAbsent(overlap, k -> Math.exp((double) overlap));
    }

    @SchedulingLogic.SchedulingConstraint("Delta for {overlaps with other cycles in this subject}.")
    private double calculateExclusionIncrease(CycleSubspanGroup prospectiveCycleSubspanGroup) {

        Set<ServiceProductCycle> prospectiveOverlaps = subjectConcurrencySnapshot.getCycleOverlaps(
                serviceProductCycle.getSubject(),
                prospectiveCycleSubspanGroup
        );

        HashSet<ServiceProductCycle> totalOverlaps = new HashSet<>(prospectiveOverlaps);
        totalOverlaps.addAll(existingExclusionCache);
        int projectedOverlaps = totalOverlaps.size();

        int overlaps = existingExclusionCache.size();

        Double projectedOverlapExponent = computeOverlapExponent(projectedOverlaps);
        Double overlapExponent = computeOverlapExponent(overlaps);


        return (projectedOverlapExponent - overlapExponent ) * scaleFactor;
    }



    private Collection<ServiceProductCycle> getExistingExclusions(ServiceProductCycle serviceProductCycle, SubjectConcurrencySnapshot registrySnapshot) {

        Collection<ServiceProductCycle> existingExclusions = new HashSet<>();
        serviceProductCycle.getServiceProducts().forEach(lessonTime -> {
            Set<ServiceProductCycle> exclusions = registrySnapshot.getCycleOverlaps(serviceProductCycle.getSubject(), lessonTime.getCycleSubspanGroup());
            existingExclusions.addAll(exclusions);
        });
        return existingExclusions;
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubSpanGroup) {

        return calculateExclusionIncrease(cycleSubSpanGroup);
    }
}
