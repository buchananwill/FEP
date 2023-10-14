package com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions;

import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;

import java.util.function.Function;

public abstract class AllocationCostFunction implements Function<CombinedCycleSubSpan, Double> {
    private boolean isActive = true;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
