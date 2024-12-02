package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryArray;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryMapRecord;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.stream.IntStream;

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
    private final ResourceFlowQueryMapRecord queryMapRecord;
    private final ResourceFlowQueryArray queryArray;

    public ResourceFlowAnalysisCostFunction(SchedulingWorkProjectSeriesCache workProjectSeriesCache, Map<Integer, Integer> loadThisFactoryThisRequest, ResourceFlowQueryHandler resourceFlowQueryHandler) {

        this.workProjectSeriesCache = workProjectSeriesCache;
        this.loadThisFactoryThisRequest = loadThisFactoryThisRequest;
        this.resourceFlowQueryHandler = resourceFlowQueryHandler;
        queryMapRecord = new ResourceFlowQueryMapRecord(loadThisFactoryThisRequest);
        ResourceFlowQueryArray tempQueryArray = new ResourceFlowQueryArray(new int[0], IntStream.empty());
        queryArray = tempQueryArray.mergeWith(queryMapRecord);
    }

    @Override
    public Double apply(CycleSubspanGroupIndexDto cycleSubspanGroup) {
        ResourceFlowQueryInterface currentWorkTaskLoad = workProjectSeriesCache.getCurrentWorkTaskLoadByWorkTaskTypeIndex(cycleSubspanGroup);
//        Collection<Integer> workTaskTypeIndexCollection = currentWorkTaskLoad.getNonZeroWorkTaskTypeIndexCollection();
//        int[] mergedLoad = new int[workTaskTypeIndexCollection.size()];
//        for (int i = 0; i < mergedLoad.length; i++) {
//            mergedLoad[i] = loadThisFactoryThisRequest.getOrDefault(i, 0) + currentWorkTaskLoad.getLoad(i);
//        }
//        for (Map.Entry<Integer, Integer> workTaskTypeIntegerEntry : loadThisFactoryThisRequest.entrySet()) {
//            Integer index = workTaskTypeIntegerEntry.getKey();
//            Integer value = workTaskTypeIntegerEntry.getValue();
//            currentWorkTaskLoad.merge(index, value, Integer::sum);
//        }

        return resourceFlowQueryHandler.getResourceFlowResponse(queryArray.mergeWith(currentWorkTaskLoad)).outcome() ? 0 : Double.POSITIVE_INFINITY;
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
