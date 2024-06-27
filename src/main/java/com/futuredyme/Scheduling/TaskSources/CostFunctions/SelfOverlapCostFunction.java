package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

public class SelfOverlapCostFunction extends AllocationCostFunction{

    private final WorkProjectSeriesFactory workProjectSeriesFactory;

    public SelfOverlapCostFunction(WorkProjectSeriesFactory workProjectSeriesFactory) {
        this.workProjectSeriesFactory = workProjectSeriesFactory;
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubspanGroup) {
        boolean selfOverlap = workProjectSeriesFactory.checkForSelfOverlap(cycleSubspanGroup);
        if (selfOverlap)
            return Double.POSITIVE_INFINITY;
        else return 0.0;
    }
}
