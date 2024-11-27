package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * This is a good implementation: it doesn't know or care about what constrains the resource flow.
 * It only cares that the load for a given query can be analyzed.
 * It can serve equally well:
 * 1. Providers (parties)
 * 2. Assets
 * However, it cannot answer queries about particular cycle subspans, because this data point is not passed through to the resource flow query handler.
 */
@Slf4j
public class ResourceFlowAnalysisCostFunction extends AllocationCostFunction{


    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;
    private final Map<Integer, Integer> loadThisFactoryThisRequest;
    private final ResourceFlowQueryHandler resourceFlowQueryHandler;


    public ResourceFlowAnalysisCostFunction(SchedulingWorkProjectSeriesCache workProjectSeriesCache, Map<Integer, Integer> loadThisFactoryThisRequest, ResourceFlowQueryHandler resourceFlowQueryHandler) {

        this.workProjectSeriesCache = workProjectSeriesCache;
        this.loadThisFactoryThisRequest = loadThisFactoryThisRequest;
        this.resourceFlowQueryHandler = resourceFlowQueryHandler;
    }

    @Override
    public Double apply(CycleSubspanGroupIndexDto cycleSubspanGroup) {
        Map<Integer, Integer> currentWorkTaskLoad = workProjectSeriesCache.getCurrentWorkTaskLoadByWorkTaskTypeIndex(cycleSubspanGroup);

        for (Map.Entry<Integer, Integer> workTaskTypeIntegerEntry : loadThisFactoryThisRequest.entrySet()) {
            Integer index = workTaskTypeIntegerEntry.getKey();
            Integer value = workTaskTypeIntegerEntry.getValue();
            currentWorkTaskLoad.merge(index, value, Integer::sum);
        }



        return resourceFlowQueryHandler.getResourceFlowResponse(new ResourceFlowQuery(currentWorkTaskLoad)).outcome() ? 0 : Double.POSITIVE_INFINITY;
    }

    private @NotNull Set<Integer> getCombinedWorkTaskTypeSet(Map<Integer, Integer> currentWorkTaskLoad) {
        Set<Integer> workTaskTypes = new HashSet<>();
        workTaskTypes.addAll(currentWorkTaskLoad.keySet());
        workTaskTypes.addAll(loadThisFactoryThisRequest.keySet());
        return workTaskTypes;
    }

    private @NotNull Map<Integer, Integer> getCombinedWorkLoad(Set<WorkTaskType> combinedWorkTaskTypeSet, Map<WorkTaskType, Integer> currentWorkTaskLoad) {
        return combinedWorkTaskTypeSet.stream().collect(Collectors.toMap(
                WorkTaskType::getWorkTaskTypeIndex,
                type -> loadThisFactoryThisRequest.getOrDefault(type.getWorkTaskTypeIndex(), 0) + currentWorkTaskLoad.getOrDefault(type, 0)
        ));
    }

    public static class Creator implements CostFunctionCreator {
        private boolean notYetLogged = true;

        private final ResourceType resourceType;

        public Creator(ResourceType resourceType) {
            this.resourceType = resourceType;
        }

        @Override
        public CycleSubspanGroupCostFunction createWith(AllocationContext allocationContext, WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            ResourceFlowQueryHandler resourceFlowQueryHandler = allocationContext.getResourceFlowQueryHandler(resourceType);
            if (resourceFlowQueryHandler == null) {
                if (notYetLogged) {
                    log.error("Resource flow query handler was null.");
                    notYetLogged = false;
                }
                return null;
            }
            SchedulingWorkProjectSeriesCache workProjectSeriesCache = allocationContext.getWorkProjectSeriesCache();
            Map<Integer, Integer> loadThisFactoryThisRequest = workProjectSeriesFactory.getWorkTaskTypeIndexBandwidthMapForTaskRequest(taskRequest);
            return new ResourceFlowAnalysisCostFunction(workProjectSeriesCache, loadThisFactoryThisRequest, resourceFlowQueryHandler);
        }
    }
}
