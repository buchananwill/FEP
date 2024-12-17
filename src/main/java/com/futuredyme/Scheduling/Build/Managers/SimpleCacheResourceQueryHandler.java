package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import com.futuredyme.Scheduling.Cache.ScheduleBuildConstraintsCache;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.PerQueryResourceFlowGraphBuilder;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowNodesData;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimpleCacheResourceQueryHandler<T> implements ResourceFlowQueryHandler {

    private final Map<ResourceFlowQueryInterface, ResourceFlowResponse> queryCache = new HashMap<>();

    private final ScheduleBuildConstraintsCache constraintsCache;

    public SimpleCacheResourceQueryHandler(ScheduleBuildConstraintsCache constraintsCache) {
        this.constraintsCache = constraintsCache;
    }

    @Override
    public @NotNull ResourceFlowResponse getResourceFlowResponse(ResourceFlowQueryInterface resourceFlowQuery) {
        return queryCache.computeIfAbsent(resourceFlowQuery, k -> computeNewFlowAnalysis(resourceFlowQuery));
    }

    private ResourceFlowResponse computeNewFlowAnalysis(ResourceFlowQueryInterface resourceFlowQuery) {
        return new PerQueryResourceFlowGraphBuilder<>(this::getInputData).getResourceFlowResponse(resourceFlowQuery);
    }

    private ResourceFlowNodesData getInputData(ResourceFlowQueryInterface query) {
        Collection<Integer> workTaskTypeIndexSet = query.getNonZeroWorkTaskTypeIndexCollection().boxed().toList();
        List<ResourceRequirementItemWithClassification> requirementList = constraintsCache.getRequirementList(workTaskTypeIndexSet);
        List<ResourceRoleSuitability> suitabilityList = constraintsCache.getSuitabilityList(workTaskTypeIndexSet);
        return new ResourceFlowNodesData(
                suitabilityList,
                requirementList
        );

    }

    @Override
    public int getCacheSize() {
        return queryCache.size();
    };
}
