package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.function.Supplier;

/** Calculates how far a candidate lesson time diverges from the ideal next allocation for this CycleFactory.
 * Designed to ensure an even spacing of the cycle's lessons across the Timetable.
 * */
public class PhaseCostFunction extends AllocationCostFunction {

    public static final int DEFAULT_SCALE_FACTOR = 128;
    private final Supplier<CycleSubspan> idealCycleSubspanSupplier;
    private final TimetableQuery dataSource;
    private final Integer scaleFactor;

    public PhaseCostFunction(Supplier<CycleSubspan> idealCycleSubspanSupplier, TimetableQuery dataSource, Integer scaleFactor) {
        this.idealCycleSubspanSupplier = idealCycleSubspanSupplier;
        this.dataSource = dataSource;
        this.scaleFactor = scaleFactor;
    }

    public static class Creator implements CostFunctionCreator {

        @Override
        public CycleSubspanGroupCostFunction createWith(AllocationContext allocationContext, WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            return new PhaseCostFunction(() -> workProjectSeriesFactory.getIdealCycleSubspanManager().peekIdealPeriod(), allocationContext.getTimetableQuery(), DEFAULT_SCALE_FACTOR);
        }
    }

    @SchedulingLogic.SchedulingConstraint("Soft: allocations for a specific LessonCycle are to be evenly spread across the Cycle.")
    private Integer phaseFromIdealPeriod(CycleSubspanGroup cycleSubSpanGroup) {

        return (int) Math.round(scaleFactor * dataSource.getPhaseDifference(
                cycleSubSpanGroup.getCycleSubspansList().get(0),
                idealCycleSubspanSupplier.get()));
    }
    @Override
    public Integer apply(CycleSubspanGroup cycleSubSpanGroup) {
        return phaseFromIdealPeriod(cycleSubSpanGroup) ;
    }
}
