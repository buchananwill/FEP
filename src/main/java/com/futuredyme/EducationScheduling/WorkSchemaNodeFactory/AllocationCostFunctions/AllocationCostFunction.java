package com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.AllocationCostFunctions;

import com.futuredyme.Entities.Time.CycleSubspanGroup;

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
