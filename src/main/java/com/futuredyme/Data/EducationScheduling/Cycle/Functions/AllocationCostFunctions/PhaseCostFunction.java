package com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Development.Annotations.SchedulingLogic;

/** Calculates how far a candidate lesson time diverges from the ideal next allocation for this CycleFactory.
 * Designed to ensure an even spacing of the cycle's lessons across the Timetable.
 * */
public class PhaseCostFunction extends AllocationCostFunction{

    private final CycleFactory functionOwner;
    private final TimetableQuery dataSource;

    public PhaseCostFunction(CycleFactory functionOwner, TimetableQuery dataSource) {
        this.functionOwner = functionOwner;
        this.dataSource = dataSource;
    }

    @SchedulingLogic.SchedulingConstraint("Soft: allocations for a specific LessonCycle are to be evenly spread across the Cycle.")
    private Double phaseFromIdealPeriod(CombinedCycleSubSpan combinedCycleSubSpan) {

        return dataSource.getPhaseDifference(
                combinedCycleSubSpan.getCycleTimeSpansList().get(0),
                functionOwner.peekIdealPeriod());
    }
    @Override
    public Double apply(CombinedCycleSubSpan combinedCycleSubSpan) {
        return phaseFromIdealPeriod(combinedCycleSubSpan);
    }
}
