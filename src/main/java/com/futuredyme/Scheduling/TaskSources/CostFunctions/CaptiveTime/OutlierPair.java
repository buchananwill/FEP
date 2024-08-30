package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.time.LocalTime;

public record OutlierPair(CycleSubspanGroup earliest, CycleSubspanGroup latest) {

    public boolean overlapsWith(CycleSubspanGroup cycleSubspanGroup) {
        return cycleSubspanGroup.overlaps(cycleSubspanGroup);
    }

    public LocalTime getEarliestStartTime() {
        return earliest.getStartTime();
    };
    public LocalTime getEarliestEndTime() {
        return latest.getEndTime();
    };
}
