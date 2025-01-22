package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.AllocationCostFunction;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CycleSubspanGroupCostFunction;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;

import java.util.List;
import java.util.function.BiFunction;

public interface AllocationCostFunctionGenerator extends BiFunction<WorkProjectFactory, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>, List<CycleSubspanGroupCostFunction>> {

}
