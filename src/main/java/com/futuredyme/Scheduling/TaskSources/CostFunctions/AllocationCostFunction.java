package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Entities.Time.CycleSubspanGroup;
import lombok.Getter;
import lombok.Setter;

import java.util.function.Function;

@Setter
@Getter
public abstract class AllocationCostFunction implements CycleSubspanGroupCostFunction {
    private boolean active = true;

}
