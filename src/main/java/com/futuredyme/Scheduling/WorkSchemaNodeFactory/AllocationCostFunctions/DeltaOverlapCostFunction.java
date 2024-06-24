package com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkConcurrencySnapshot;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkTaskTypeConcurrencySnapshot;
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
    private final WorkTaskTypeConcurrencySnapshot workConcurrencySnapshot;
    private final Set<WorkProjectSeries> existingExclusionCache;
    private final double scaleFactor;

    public DeltaOverlapCostFunction(WorkProjectSeries workProjectSeries, WorkTaskTypeConcurrencySnapshot workConcurrencySnapshot, Integer providerNumber, Double strengthFactor) {
        this.workProjectSeries = workProjectSeries;
        this.workConcurrencySnapshot = workConcurrencySnapshot;
        existingExclusionCache = Set.copyOf(getExistingExclusions(workProjectSeries, workConcurrencySnapshot));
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

        Set<WorkProjectSeries> prospectiveOverlaps = workConcurrencySnapshot.getCycleOverlaps(
                workProjectSeries.getWorkTaskType(),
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



    private Collection<WorkProjectSeries> getExistingExclusions(WorkProjectSeries workProjectSeries, WorkTaskTypeConcurrencySnapshot registrySnapshot) {

        Collection<WorkProjectSeries> existingExclusions = new HashSet<>();
        workProjectSeries.getWorkTaskSeriesSetView().forEach(lessonTime -> {
            Set<WorkProjectSeries> exclusions = registrySnapshot.getCycleOverlaps(workProjectSeries.getWorkTaskType(), lessonTime.getCycleSubspanGroup());
            existingExclusions.addAll(exclusions);
        });
        return existingExclusions;
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubSpanGroup) {

        return calculateExclusionIncrease(cycleSubSpanGroup);
    }
}
