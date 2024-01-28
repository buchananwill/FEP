package com.futuredyme.Domain.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Generic.Timetables.Models.CycleSubspanGroup;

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
