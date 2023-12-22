package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;

import java.util.List;
import java.util.function.Function;

public interface AllocationCostCalculator extends Function<CycleFactory, List<AllocationCostFunction>> {

}
