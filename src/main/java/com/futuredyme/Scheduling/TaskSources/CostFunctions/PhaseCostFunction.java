package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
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
public class PhaseCostFunction extends AllocationCostFunction{

    private final Supplier<Integer> idealCycleSubspanSupplier;
    private final TimetableQuery dataSource;

    public PhaseCostFunction(Supplier<Integer> idealCycleSubspanSupplier, TimetableQuery dataSource) {
        this.idealCycleSubspanSupplier = idealCycleSubspanSupplier;
        this.dataSource = dataSource;
    }

    public static class Creator implements CostFunctionCreator {

        @Override
        public CycleSubspanGroupCostFunction createWith(AllocationContext allocationContext, WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            return new PhaseCostFunction(() -> workProjectSeriesFactory.getIdealCycleSubspanManager().peekIdealPeriod(), allocationContext.getTimetableQuery());
        }
    }

    @SchedulingLogic.SchedulingConstraint("Soft: allocations for a specific LessonCycle are to be evenly spread across the Cycle.")
    private Double phaseFromIdealPeriod(CycleSubspanGroupIndexDto cycleSubSpanGroup) {

        return dataSource.getPhaseDifference(
                Integer.parseInt(cycleSubSpanGroup.cycleSubspanIndexList().split(",")[0].trim()),
                idealCycleSubspanSupplier.get());
    }
    @Override
    public Double apply(CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        return phaseFromIdealPeriod(cycleSubSpanGroup);
    }
}
