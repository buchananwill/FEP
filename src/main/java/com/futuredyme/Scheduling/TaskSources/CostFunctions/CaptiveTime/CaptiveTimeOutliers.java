package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;

import java.time.Duration;

public interface CaptiveTimeOutliers {

    Duration computeCaptiveTimeDelta(CycleSlice cycleSlice);

}
