package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowGraphBuilder;
import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowNodesData;
import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowQueryHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SimpleCacheResourceQueryHandler<T> implements ResourceFlowQueryHandler {

    private final Map<ResourceFlowQuery, ResourceFlowResponse> queryCache = new HashMap<>();

    private final Map<Long, List<ResourceRoleSuitability<T>>> suitabilities;
    private final Map<Long, List<ResourceRequirementItemWithClassification<T>>> workTaskTypeIdToRequirementsMap;

    public SimpleCacheResourceQueryHandler(List<? extends ResourceRoleSuitability<T>> suitabilities, List<? extends ResourceRequirementItemWithClassification<T>> classifications) {
        this.suitabilities = suitabilities.stream().collect(Collectors.groupingBy(ResourceRoleSuitability::getResourceRequirementItemId));
        workTaskTypeIdToRequirementsMap = classifications.stream().collect(Collectors.groupingBy(ResourceRequirementItemWithClassification<T>::getWorkTaskTypeId));
    }

    @Override
    public @NotNull ResourceFlowResponse getResourceFlowResponse(ResourceFlowQuery resourceFlowQuery) {
        return queryCache.computeIfAbsent(resourceFlowQuery, k -> computeNewFlowAnalysis(resourceFlowQuery));
    }

    private ResourceFlowResponse computeNewFlowAnalysis(ResourceFlowQuery resourceFlowQuery) {
        return new ResourceFlowGraphBuilder<>(this::getInputData).getResourceFlowResponse(resourceFlowQuery);
    }

    private ResourceFlowNodesData<T> getInputData(ResourceFlowQuery query) {
        List<ResourceRequirementItemWithClassification<T>> requirementList = query.workTaskTypeIdToLoadMap().keySet().stream().map(workTaskTypeIdToRequirementsMap::get).flatMap(Collection::stream).toList();
        List<ResourceRoleSuitability<T>> suitabilityList = requirementList.stream().map(ResourceRequirementItemWithClassification<T>::getResourceRequirementItemId).map(suitabilities::get).flatMap(Collection::stream).toList();
        return new ResourceFlowNodesData<>(
                suitabilityList,
                requirementList
        );

    }
}
