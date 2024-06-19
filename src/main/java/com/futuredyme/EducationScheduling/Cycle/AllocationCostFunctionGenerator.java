package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;

import java.util.List;
import java.util.function.Function;

public interface AllocationCostFunctionGenerator extends Function<WorkProjectSeriesFactory, List<AllocationCostFunction>> {

}
