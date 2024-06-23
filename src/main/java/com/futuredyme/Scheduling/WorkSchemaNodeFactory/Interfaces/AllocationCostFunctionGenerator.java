package com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;

import java.util.List;
import java.util.function.BiFunction;

public interface AllocationCostFunctionGenerator extends BiFunction<WorkProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, List<AllocationCostFunction>> {

}
