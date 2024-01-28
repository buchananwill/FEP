package com.futuredyme.Domain.EducationScheduling.Cycle;

import com.futuredyme.Domain.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;

import java.util.List;
import java.util.function.Function;

public interface AllocationCostCalculator extends Function<CycleFactory, List<AllocationCostFunction>> {

}
