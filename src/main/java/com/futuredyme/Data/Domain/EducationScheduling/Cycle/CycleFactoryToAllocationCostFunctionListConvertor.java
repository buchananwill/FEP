package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;

import java.util.List;
import java.util.function.Function;

public interface CycleFactoryToAllocationCostFunctionListConvertor extends Function<CycleFactory, List<AllocationCostFunction>> {

}
