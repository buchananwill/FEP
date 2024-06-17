package com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Development.Annotations.SchedulingLogic;

/** Calculates how far a candidate lesson time diverges from the ideal next allocation for this CycleFactory.
 * Designed to ensure an even spacing of the cycle's lessons across the Timetable.
 * */
public class PhaseCostFunction extends AllocationCostFunction{

    private final WorkProjectSeriesFactory functionOwner;
    private final TimetableQuery dataSource;

    public PhaseCostFunction(WorkProjectSeriesFactory functionOwner, TimetableQuery dataSource) {
        this.functionOwner = functionOwner;
        this.dataSource = dataSource;
    }

    @SchedulingLogic.SchedulingConstraint("Soft: allocations for a specific LessonCycle are to be evenly spread across the Cycle.")
    private Double phaseFromIdealPeriod(CycleSubspanGroup cycleSubSpanGroup) {

        return dataSource.getPhaseDifference(
                cycleSubSpanGroup.getCycleSubspansList().get(0),
                functionOwner.peekIdealPeriod());
    }
    @Override
    public Double apply(CycleSubspanGroup cycleSubSpanGroup) {
        return phaseFromIdealPeriod(cycleSubSpanGroup);
    }
}
