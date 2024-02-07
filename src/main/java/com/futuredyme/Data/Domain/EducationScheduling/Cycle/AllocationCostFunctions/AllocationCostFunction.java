package com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;

import java.util.function.Function;

public abstract class AllocationCostFunction implements Function<CycleSubspanGroup, Double> {
    private boolean active = true;

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
