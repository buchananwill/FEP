package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowGraphBuilder;
import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowNodesData;
import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowQueryHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PartySimpleCacheResourceQueryHandler implements ResourceFlowQueryHandler {

    private final Map<ResourceFlowQuery, ResourceFlowResponse> queryCache = new HashMap<>();

    private final Map<Long, List<RelevantProviderRoleSuitability>> suitabilities;
    private final Map<Long, List<IndividualClassificationsOnProviderRoleSuitability>> workTaskTypeIdToRequirementsMap;

    public PartySimpleCacheResourceQueryHandler(List<RelevantProviderRoleSuitability> suitabilities, List<IndividualClassificationsOnProviderRoleSuitability> classifications) {
        this.suitabilities = suitabilities.stream().collect(Collectors.groupingBy(RelevantProviderRoleSuitability::getResourceRequirementItemId));
        workTaskTypeIdToRequirementsMap = classifications.stream().collect(Collectors.groupingBy(IndividualClassificationsOnProviderRoleSuitability::getWorkTaskTypeId));
    }

    @Override
    public @NotNull ResourceFlowResponse getResourceFlowResponse(ResourceFlowQuery resourceFlowQuery) {
        return queryCache.computeIfAbsent(resourceFlowQuery, k -> computeNewFlowAnalysis(resourceFlowQuery));
    }

    private ResourceFlowResponse computeNewFlowAnalysis(ResourceFlowQuery resourceFlowQuery) {
        return new ResourceFlowGraphBuilder(this::getInputData).getResourceFlowResponse(resourceFlowQuery);
    }

    private ResourceFlowNodesData getInputData(ResourceFlowQuery query) {
        List<IndividualClassificationsOnProviderRoleSuitability> requirementList = query.workTaskTypeIdToLoadMap().keySet().stream().map(workTaskTypeIdToRequirementsMap::get).flatMap(Collection::stream).toList();
        List<RelevantProviderRoleSuitability> suitabilityList = requirementList.stream().map(IndividualClassificationsOnProviderRoleSuitability::getResourceRequirementItemId).map(suitabilities::get).flatMap(Collection::stream).toList();
        return new ResourceFlowNodesData(
                suitabilityList,
                requirementList
        );

    }
}
