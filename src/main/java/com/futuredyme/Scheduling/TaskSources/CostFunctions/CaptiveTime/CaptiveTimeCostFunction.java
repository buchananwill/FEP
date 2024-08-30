package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.AllocationCostFunction;

public class CaptiveTimeCostFunction extends AllocationCostFunction {

    private final CaptiveTimeOutliers outliersMap;

    private final Double costCoefficient;

    public CaptiveTimeCostFunction(CaptiveTimeOutliers captiveTimeOutliers, Double costCoefficient) {
        this.outliersMap = captiveTimeOutliers;
        this.costCoefficient = costCoefficient;
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubspanGroup) {
        return (double) outliersMap.computeCaptiveTimeDelta(cycleSubspanGroup).toMinutes() * costCoefficient;
    }
}
