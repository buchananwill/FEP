package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions.AllocationCostFunction;

import java.util.List;
import java.util.function.Function;

public interface AllocationCostCalculator extends Function<CycleFactory, List<AllocationCostFunction>> {

}
