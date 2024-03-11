package com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.SubjectConcurrencySnapshot;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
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

    private final WorkProjectSeries workProjectSeries;
    private final SubjectConcurrencySnapshot subjectConcurrencySnapshot;
    private final Set<WorkProjectSeries> existingExclusionCache;
    private final double scaleFactor;

    public DeltaOverlapCostFunction(WorkProjectSeries workProjectSeries, SubjectConcurrencySnapshot subjectConcurrencySnapshot, Integer providerNumber, Double strengthFactor) {
        this.workProjectSeries = workProjectSeries;
        this.subjectConcurrencySnapshot = subjectConcurrencySnapshot;
        existingExclusionCache = Set.copyOf(getExistingExclusions(workProjectSeries, subjectConcurrencySnapshot));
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

        Set<WorkProjectSeries> prospectiveOverlaps = subjectConcurrencySnapshot.getCycleOverlaps(
                workProjectSeries.getKnowledgeDomain(),
                prospectiveCycleSubspanGroup
        );

        HashSet<WorkProjectSeries> totalOverlaps = new HashSet<>(prospectiveOverlaps);
        totalOverlaps.addAll(existingExclusionCache);
        int projectedOverlaps = totalOverlaps.size();

        int overlaps = existingExclusionCache.size();

        Double projectedOverlapExponent = computeOverlapExponent(projectedOverlaps);
        Double overlapExponent = computeOverlapExponent(overlaps);


        return (projectedOverlapExponent - overlapExponent ) * scaleFactor;
    }



    private Collection<WorkProjectSeries> getExistingExclusions(WorkProjectSeries workProjectSeries, SubjectConcurrencySnapshot registrySnapshot) {

        Collection<WorkProjectSeries> existingExclusions = new HashSet<>();
        workProjectSeries.getWorkTaskSeriesSetView().forEach(lessonTime -> {
            Set<WorkProjectSeries> exclusions = registrySnapshot.getCycleOverlaps(workProjectSeries.getKnowledgeDomain(), lessonTime.getCycleSubspanGroup());
            existingExclusions.addAll(exclusions);
        });
        return existingExclusions;
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubSpanGroup) {

        return calculateExclusionIncrease(cycleSubSpanGroup);
    }
}
