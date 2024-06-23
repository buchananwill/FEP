package com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;

import java.util.List;
import java.util.function.BiFunction;

public interface AllocationCostFunctionGenerator extends BiFunction<WorkProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, List<AllocationCostFunction>> {

}
