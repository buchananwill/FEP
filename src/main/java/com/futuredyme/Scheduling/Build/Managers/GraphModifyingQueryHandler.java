package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import com.futuredyme.EntityViews.WorkTaskTypeAreaRankDto;
import com.futuredyme.Scheduling.Cache.ScheduleBuildConstraintsCache;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowGraph;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowGraphInterface;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowNodesData;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.IntStream;

public class GraphModifyingQueryHandler implements ResourceFlowQueryHandler {

    private final Map<ResourceFlowQueryInterface, ResourceFlowResponse> queryCache = new HashMap<>();
    private final ScheduleBom scheduleBom;
    private final ResourceType resourceType;
    private final ResourceFlowGraphInterface flowGraphInterface = new ResourceFlowGraph();

    public GraphModifyingQueryHandler(ScheduleBom scheduleBom, ResourceType resourceType) {
        this.scheduleBom = scheduleBom;
        this.resourceType = resourceType;
        initializeGraph();
    }

    private void initializeGraph() {
        ScheduleBuildConstraintsCache scheduleBuildConstraintsCache = getScheduleBuildConstraintsCache();

        // Set up all possible task nodes.
        WorkTaskTypeAreaRankDto[] workTaskTypeIdCollection = scheduleBom.getWorkTaskTypeData().getWorkTaskTypeAreaRankDtos();
        List<Integer> integerList = IntStream.range(0, workTaskTypeIdCollection.length).boxed().toList();
        List<ResourceRequirementItemWithClassification> requirementList = scheduleBuildConstraintsCache.getRequirementList(integerList);
        for (ResourceRequirementItemWithClassification resourceRequirementItemWithClassification : requirementList) {
            Long taskId = resourceRequirementItemWithClassification.getResourceRequirementItemId();
            flowGraphInterface.addTask(taskId, 0);
        }

        // Set up all possible resource nodes.
        List<ResourceRoleSuitability> suitabilityList = scheduleBuildConstraintsCache.getSuitabilityList(integerList);
        for (ResourceRoleSuitability resourceRoleSuitability : suitabilityList) {
            Long baseResourceId = resourceRoleSuitability.getBaseResourceId();
            flowGraphInterface.addResourceIfNotPresent(baseResourceId, 1);
            Long taskId = resourceRoleSuitability.getResourceRequirementItemId();
            flowGraphInterface.addTaskResourcePath(taskId, baseResourceId, 1);
        }
    }

    private ScheduleBuildConstraintsCache getScheduleBuildConstraintsCache() {
        return resourceType.equals(ResourceType.ASSET) ? scheduleBom.getAssetRoleData() : scheduleBom.getProviderRoleData();
    }

    @Override
    public @NotNull ResourceFlowResponse getResourceFlowResponse(ResourceFlowQueryInterface resourceFlowQuery) {
        return queryCache.computeIfAbsent(resourceFlowQuery, k -> computeNewFlowAnalysis(resourceFlowQuery));
    }

    @Override
    public int getCacheSize() {
        return queryCache.size();
    }

    private ResourceFlowResponse computeNewFlowAnalysis(ResourceFlowQueryInterface resourceFlowQuery) {
        ResourceFlowNodesData inputData = getInputData(resourceFlowQuery);
        int totalLoad = 0;
        flowGraphInterface.resetEdgeAccessCache();
        totalLoad = updateEdgeWeights(resourceFlowQuery, inputData, totalLoad);

        double maxFlow = flowGraphInterface.computeMaxFlow();

        ResourceFlowResponse resourceFlowResponse = new ResourceFlowResponse(
                (int) Math.round(maxFlow),
                totalLoad,
                maxFlow >= totalLoad
        );

        flowGraphInterface.setCachedEdgesToWeightZero();


        return resourceFlowResponse;
    }

    private int updateEdgeWeights(ResourceFlowQueryInterface resourceFlowQuery, ResourceFlowNodesData inputData, int totalLoad) {
        for (ResourceRequirementItemWithClassification resourceRequirementItem : inputData.resourceRequirementItems()) {
            int load = resourceFlowQuery.getLoad(resourceRequirementItem.getWorkTaskTypeIndex());
            totalLoad += load;
            flowGraphInterface.setTaskLoad(resourceRequirementItem.getResourceRequirementItemId(), load);
        }
        return totalLoad;
    }

    private ResourceFlowNodesData getInputData(ResourceFlowQueryInterface query) {
        List<Integer> workTaskTypeIndexSet = query.getNonZeroWorkTaskTypeIndexCollection().boxed().toList();
        ScheduleBuildConstraintsCache scheduleBuildConstraintsCache = getScheduleBuildConstraintsCache();
        List<ResourceRequirementItemWithClassification> requirementList = scheduleBuildConstraintsCache.getRequirementList(workTaskTypeIndexSet);
        List<ResourceRoleSuitability> suitabilityList = scheduleBuildConstraintsCache.getSuitabilityList(workTaskTypeIndexSet);
        return new ResourceFlowNodesData(
                suitabilityList,
                requirementList
        );

    }


}
