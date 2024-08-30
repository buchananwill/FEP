package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.time.Duration;

public interface CaptiveTimeOutliers {

    Duration computeCaptiveTimeDelta(CycleSubspanGroup cycleSubspanGroup);

}
