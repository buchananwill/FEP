package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.util.function.Function;

public interface CycleSubspanGroupCostFunction extends Function<CycleSubspanGroupIndexDto, Double> {
}
