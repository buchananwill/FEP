package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;

import java.time.LocalTime;

public record OutlierPair(CycleSlice earliest, CycleSlice latest) implements CycleSlice {

    public boolean overlapsWith(CycleSlice cycleSlice) {
        return cycleSlice.overlaps(cycleSlice);
    }

    public LocalTime getEarliestStartTime() {
        return earliest.getStartTime();
    };
    public LocalTime getEarliestEndTime() {
        return latest.getEndTime();
    };

    @Override
    public LocalTime getStartTime() {
        return earliest().getStartTime();
    }

    @Override
    public int getCycleDay() {
        return earliest().getCycleDay();
    }

    @Override
    public LocalTime getEndTime() {
        return latest().getEndTime();
    }


}
