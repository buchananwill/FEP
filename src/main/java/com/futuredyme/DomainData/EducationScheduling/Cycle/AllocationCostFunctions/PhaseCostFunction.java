package com.futuredyme.DomainData.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Scheduling.Functions.TimetableQuery;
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
