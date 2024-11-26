package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/** Compiles a list of the lessonCycles that already share the same subject and at least one TimetablePeriod.
 * Compiles a second list for the same criteria with respect to a candidate lessonTime for the owning CycleFactory.
 * Returns the number of LessonCycles in the second list but not the first.
 * */
public class DeltaOverlapClassificationCostFunction<T extends LongIdentifiable> extends AllocationCostFunction {

    /**
     * TODO: Make this not static as it is a memory leak!
     * */
    private static final ConcurrentHashMap<Integer, Double> exponentialLookUpTable = new ConcurrentHashMap<>();

    @SchedulingLogic.Assumption("All Knowledge domains use the same scale factor.")
    private static final ConcurrentHashMap<Double, Double> scaleFactorLookUpTable = new ConcurrentHashMap<>();

    private final WorkProjectSeries workProjectSeries;
    private final WorkTaskTypeConcurrencySnapshot<T> workConcurrencySnapshot;
    private final Set<WorkProjectSeries> existingExclusionCache;
    private final double scaleFactor;

    protected DeltaOverlapClassificationCostFunction(WorkProjectSeries workProjectSeries, WorkTaskTypeConcurrencySnapshot<T> workConcurrencySnapshot, Double strengthFactor) {
        this.workProjectSeries = workProjectSeries;
        this.workConcurrencySnapshot = workConcurrencySnapshot;
        existingExclusionCache = Set.copyOf(getExistingExclusions(workProjectSeries, workConcurrencySnapshot));
        this.scaleFactor = strengthFactor;
    }

    private Collection<WorkProjectSeries> getExistingExclusions(WorkProjectSeries workProjectSeries, WorkTaskTypeConcurrencySnapshot<T> registrySnapshot) {

        Collection<WorkProjectSeries> existingExclusions = new HashSet<>();
        workProjectSeries.getWorkTaskSeriesSetView().forEach(lessonTime -> {
            Set<WorkProjectSeries> exclusions = registrySnapshot.getCycleOverlaps(getWorkTaskTypeIndex(), lessonTime.getCycleSubspanGroup());
            existingExclusions.addAll(exclusions);
        });
        return existingExclusions;
    }

    private int getWorkTaskTypeIndex() {
        return Math.toIntExact(workProjectSeries.getWorkTaskType().getWorkTaskTypeIndex());
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubSpanGroup) {

        return calculateExclusionIncrease(cycleSubSpanGroup);
    }

    @SchedulingLogic.SchedulingConstraint("Delta for {overlaps with other workProjectSeries in this WorkTaskType classification}.")
    private double calculateExclusionIncrease(CycleSubspanGroup prospectiveCycleSubspanGroup) {

        Set<WorkProjectSeries> prospectiveOverlaps = workConcurrencySnapshot.getCycleOverlaps(
                getWorkTaskTypeIndex(),
                prospectiveCycleSubspanGroup
        );

        HashSet<WorkProjectSeries> totalOverlaps = new HashSet<>(prospectiveOverlaps);
        totalOverlaps.addAll(existingExclusionCache);
        int projectedOverlaps = totalOverlaps.size();

        int overlaps = existingExclusionCache.size();

        Double projectedOverlapExponent = computeConcurrencyExponent(projectedOverlaps);
        Double overlapExponent = computeConcurrencyExponent(overlaps);


        return (projectedOverlapExponent - overlapExponent ) * scaleFactor;
    }

    @NotNull
    private static Double computeConcurrencyExponent(Integer concurrency) {
        return exponentialLookUpTable.computeIfAbsent(concurrency, k -> Math.exp((double) concurrency));
    }

    public static class Creator<T extends LongIdentifiable> implements CostFunctionCreator{


        private final Function<AllocationContext, WorkTaskTypeConcurrencySnapshot<T>> snapshotFunction;

        public Creator(Function<AllocationContext, WorkTaskTypeConcurrencySnapshot<T>> snapshotFunction) {

            this.snapshotFunction = snapshotFunction;
        }



        @Override
        public CycleSubspanGroupCostFunction createWith(AllocationContext allocationContext, WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            WorkTaskTypeConcurrencySnapshot<T> partySnapshot = snapshotFunction.apply(allocationContext);
            return new DeltaOverlapClassificationCostFunction<>(workProjectSeriesFactory.getWorkProjectSeries(), partySnapshot, 1D );

        }
    }
}
