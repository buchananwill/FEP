package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;

import java.util.List;
import java.util.function.Function;

public interface AllocationCostCalculator extends Function<CycleFactory, List<AllocationCostFunction>> {

}
