package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitabilityId;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ResourceFlowGraphBuilder implements ResourceFlowQueryHandler {

    private final Function<ResourceFlowQuery, ResourceFlowNodesData> inputDataSource;

    public ResourceFlowGraphBuilder(Function<ResourceFlowQuery, ResourceFlowNodesData> inputDataSource) {
        this.inputDataSource = inputDataSource;
    }

    @Override
    public @NotNull ResourceFlowResponse getResourceFlowResponse(ResourceFlowQuery resourceFlowQuery) {
        Map<Long, Integer> queryTargets = resourceFlowQuery.workTaskTypeIdToLoadMap();
        ResourceFlowNodesData resourceFlowNodesData = inputDataSource.apply(resourceFlowQuery);
        List<RelevantProviderRoleSuitability> byIdResourceRequirementItemIdIn = resourceFlowNodesData.providerRoleSuitabilities();
        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems = resourceFlowNodesData.resourceRequirementItems();
        ResourceFlowGraphInterface resourceFlowGraph = new ResourceFlowGraph();
        Map<Long, List<RelevantProviderRoleSuitability>> longListMap = byIdResourceRequirementItemIdIn.stream().collect(Collectors.groupingBy(RelevantProviderRoleSuitability::getResourceRequirementItemId));

        Set<Long> partyIds = byIdResourceRequirementItemIdIn.stream().map(RelevantProviderRoleSuitability::getId).map(RelevantProviderRoleSuitabilityId::getPartyId).collect(Collectors.toSet());

        // Add Resource nodes and edges from Resource nodes to Sink
        resourceFlowGraph.addResources(partyIds);

        int totalResourcesRequired = 0;

        // Add RRI nodes and edges from Source to RRI nodes
        for (IndividualClassificationsOnProviderRoleSuitability queryItem : resourceRequirementItems) {
            Integer countForThisRri = queryTargets.get(queryItem.getWorkTaskTypeId());
            resourceFlowGraph.addTask(queryItem.getId(), countForThisRri);
            totalResourcesRequired += countForThisRri;

            // Connect Resource to suitable RRI nodes
            for (RelevantProviderRoleSuitability suitableResource : longListMap.getOrDefault(queryItem.getId(), new ArrayList<>())) {
                resourceFlowGraph.addTaskResourcePath(queryItem.getId(), suitableResource.getPartyId());
            }
        }

        double flowValue = resourceFlowGraph.computeMaxFlow();

        return new ResourceFlowResponse(
                (int) Math.round(flowValue),
                totalResourcesRequired,
                flowValue >= totalResourcesRequired
        );
    }

}
