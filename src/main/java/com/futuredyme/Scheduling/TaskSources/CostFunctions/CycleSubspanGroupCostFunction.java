package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;

import java.util.function.Function;

public interface CycleSubspanGroupCostFunction extends Function<CycleSubspanGroupIndexDto, Double> {
}
