package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;

import java.time.LocalTime;

public class GenericCycleSlice implements CycleSlice {

    private final LocalTime startTime;
    private final LocalTime endTime;
    private final int cycleDay;

    @Override
    public String toString() {
        return "GenericCycleSlice{" +
                "startTime=" + startTime +
                ", endTime=" + endTime +
                ", cycleDay=" + cycleDay +
                '}';
    }

    public GenericCycleSlice(LocalTime startTime, LocalTime endTime, int cycleDay) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.cycleDay = cycleDay;
    }

    @Override
    public LocalTime getStartTime() {
        return this.startTime;
    }

    @Override
    public int getCycleDay() {
        return cycleDay;
    }

    @Override
    public LocalTime getEndTime() {
        return endTime;
    }
}
