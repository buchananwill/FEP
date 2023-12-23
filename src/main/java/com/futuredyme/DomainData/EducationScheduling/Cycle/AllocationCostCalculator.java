package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.DomainData.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;

import java.util.List;
import java.util.function.Function;

public interface AllocationCostCalculator extends Function<CycleFactory, List<AllocationCostFunction>> {

}
