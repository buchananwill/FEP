package com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetableQuery;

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

    private Double phaseFromIdealPeriod(LessonTime lessonTime) {

        return dataSource.getPhaseDifference(
                lessonTime.getTimetablePeriods().get(0),
                functionOwner.peekIdealPeriod());
    }
    @Override
    public Double apply(LessonTime lessonTime) {
        return phaseFromIdealPeriod(lessonTime);
    }
}
