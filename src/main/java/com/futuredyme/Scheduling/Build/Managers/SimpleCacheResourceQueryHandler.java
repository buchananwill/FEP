package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import com.futuredyme.Scheduling.Cache.ScheduleBuildConstraintsCache;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowGraphBuilder;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowNodesData;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class SimpleCacheResourceQueryHandler<T> implements ResourceFlowQueryHandler {

    private final Map<ResourceFlowQuery, ResourceFlowResponse> queryCache = new HashMap<>();

    private final ScheduleBuildConstraintsCache<T> constraintsCache;

    public SimpleCacheResourceQueryHandler(ScheduleBuildConstraintsCache<T> constraintsCache) {
        this.constraintsCache = constraintsCache;
    }

    @Override
    public @NotNull ResourceFlowResponse getResourceFlowResponse(ResourceFlowQuery resourceFlowQuery) {
        return queryCache.computeIfAbsent(resourceFlowQuery, k -> computeNewFlowAnalysis(resourceFlowQuery));
    }

    private ResourceFlowResponse computeNewFlowAnalysis(ResourceFlowQuery resourceFlowQuery) {
        return new ResourceFlowGraphBuilder<>(this::getInputData).getResourceFlowResponse(resourceFlowQuery);
    }

    private ResourceFlowNodesData<T> getInputData(ResourceFlowQuery query) {
        Set<Integer> workTaskTypeIndexSet = query.getWorkTaskTypeIndexSet();
        List<ResourceRequirementItemWithClassification<T>> requirementList = constraintsCache.getRequirementList(workTaskTypeIndexSet);
        List<ResourceRoleSuitability<T>> suitabilityList = constraintsCache.getSuitabilityList(workTaskTypeIndexSet);
        return new ResourceFlowNodesData<>(
                suitabilityList,
                requirementList
        );

    }
}
