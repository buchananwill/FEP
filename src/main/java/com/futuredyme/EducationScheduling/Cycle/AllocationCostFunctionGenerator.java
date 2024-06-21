package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

public interface AllocationCostFunctionGenerator extends BiFunction<WorkProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, List<AllocationCostFunction>> {

}
