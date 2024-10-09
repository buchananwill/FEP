package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ResourceFlowAnalysisCostFunction extends AllocationCostFunction{


    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;
    private final Map<WorkTaskType, Integer> loadThisFactoryThisRequest;
    private final ResourceFlowQueryHandler resourceFlowQueryHandler;


    public ResourceFlowAnalysisCostFunction(SchedulingWorkProjectSeriesCache workProjectSeriesCache, Map<WorkTaskType, Integer> loadThisFactoryThisRequest, ResourceFlowQueryHandler resourceFlowQueryHandler) {

        this.workProjectSeriesCache = workProjectSeriesCache;
        this.loadThisFactoryThisRequest = loadThisFactoryThisRequest;
        this.resourceFlowQueryHandler = resourceFlowQueryHandler;
    }

    public static class Creator implements CostFunctionCreator {

        @Override
        public CycleSubspanGroupCostFunction createWith(AllocationContext allocationContext, WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            SchedulingWorkProjectSeriesCache workProjectSeriesCache = allocationContext.getWorkProjectSeriesCache();
            Map<WorkTaskType, Integer> loadThisFactoryThisRequest = workProjectSeriesFactory.getTaskRequestToWorkTaskTypeBandwidthMap(taskRequest);
            ResourceFlowQueryHandler resourceFlowQueryHandler = allocationContext.getResourceFlowQueryHandler();
            return new ResourceFlowAnalysisCostFunction(workProjectSeriesCache, loadThisFactoryThisRequest, resourceFlowQueryHandler);
        }
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubspanGroup) {
        Map<WorkTaskType, Integer> currentWorkTaskLoad = workProjectSeriesCache.getCurrentWorkTaskLoad(cycleSubspanGroup);
        Set<WorkTaskType> workTaskTypes = new HashSet<>();
        workTaskTypes.addAll(currentWorkTaskLoad.keySet());
        workTaskTypes.addAll(loadThisFactoryThisRequest.keySet());
        Map<Long, Integer> combinedLoad = workTaskTypes.stream().collect(Collectors.toMap(
                WorkTaskType::getId,
                type -> loadThisFactoryThisRequest.getOrDefault(type, 0) + currentWorkTaskLoad.getOrDefault(type, 0)
        ));
        return resourceFlowQueryHandler.getResourceFlowResponse(new ResourceFlowQuery(combinedLoad)).outcome() ? 0 : Double.POSITIVE_INFINITY;
    }
}
