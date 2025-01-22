package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTypeConcurrencySnapshot;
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

    private final WorkProjectFactory workProject;
    private final WorkTypeConcurrencySnapshot<T> workConcurrencySnapshot;
    private final Set<WorkProjectFactory> existingExclusionCache;
    private final double scaleFactor;

    protected DeltaOverlapClassificationCostFunction(WorkProjectFactory workProject, WorkTypeConcurrencySnapshot<T> workConcurrencySnapshot, Double strengthFactor) {
        this.workProject = workProject;
        this.workConcurrencySnapshot = workConcurrencySnapshot;
        existingExclusionCache = Set.copyOf(getExistingExclusions(workProject, workConcurrencySnapshot));
        this.scaleFactor = strengthFactor;
    }

    private Collection<WorkProjectFactory> getExistingExclusions(WorkProjectFactory workProject, WorkTypeConcurrencySnapshot<T> registrySnapshot) {

        Collection<WorkProjectFactory> existingExclusions = new HashSet<>();
        workProject.getAllocationSet().forEach(lessonTime -> {
            Set<WorkProjectFactory> exclusions = registrySnapshot.getCycleOverlapsForWorkType(getWorkTypeIndex(), lessonTime);
            existingExclusions.addAll(exclusions);
        });
        return existingExclusions;
    }

    private int getWorkTypeIndex() {
        return Math.toIntExact(workProject.getWorkTypeZeroIndex());
    }

    @Override
    public Double apply(CycleSubspanGroupIndexDto cycleSubSpanGroup) {

        return calculateExclusionIncrease(cycleSubSpanGroup);
    }

    @SchedulingLogic.SchedulingConstraint("Delta for {overlaps with other workProject in this WorkType classification}.")
    private double calculateExclusionIncrease(CycleSubspanGroupIndexDto prospectiveCycleSubspanGroup) {

        Set<WorkProjectFactory> prospectiveOverlaps = workConcurrencySnapshot.getCycleOverlapsForWorkType(
                getWorkTypeIndex(),
                prospectiveCycleSubspanGroup
        );

        HashSet<WorkProjectFactory> totalOverlaps = new HashSet<>(prospectiveOverlaps);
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


        private final Function<SchedulingContext, WorkTypeConcurrencySnapshot<T>> snapshotFunction;

        public Creator(Function<SchedulingContext, WorkTypeConcurrencySnapshot<T>> snapshotFunction) {

            this.snapshotFunction = snapshotFunction;
        }



        @Override
        public CycleSubspanGroupCostFunction createWith(SchedulingContext schedulingContext, WorkProjectFactory workProjectFactory, TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest) {
            WorkTypeConcurrencySnapshot<T> partySnapshot = snapshotFunction.apply(schedulingContext);
            return new DeltaOverlapClassificationCostFunction<>(workProjectFactory, partySnapshot, 1D );

        }
    }
}
