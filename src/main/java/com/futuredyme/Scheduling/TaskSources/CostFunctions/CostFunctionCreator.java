package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;

public interface CostFunctionCreator {

    CycleSubspanGroupCostFunction createWith(SchedulingContext schedulingContext, WorkProjectFactory workProjectFactory, TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest);

}
