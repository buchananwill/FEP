package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class DynamicCapacityGraphBuilder {


    private final ResourceFlowQuery resourceFlowQuery;
    private final ResourceFlowNodesData resourceFlowNodesData;
    private final Map<Long, Party> longPartyMap;

    public DynamicCapacityGraphBuilder(ResourceFlowQuery resourceFlowQuery, ResourceFlowNodesData resourceFlowNodesData, Map<Long, Party> longPartyMap) {

        this.resourceFlowQuery = resourceFlowQuery;
        this.resourceFlowNodesData = resourceFlowNodesData;
        this.longPartyMap = longPartyMap;
    }

    public ResourceFlowResponse computeFlowTest() {
        ResourceFlowGraph resourceFlowGraph = new ResourceFlowGraph();
        // Add the parties as resources
        resourceFlowGraph.addResources(longPartyMap.keySet());

        // Prepare the suitability connection map
        Map<Long, List<RelevantProviderRoleSuitability>> rriIdToSuitabilityListMap = resourceFlowNodesData.providerRoleSuitabilities().stream().collect(Collectors.groupingBy(RelevantProviderRoleSuitability::getResourceRequirementItemId));

        AtomicInteger totalTaskArea = new AtomicInteger();

        // Add the tasks and connected via the suitabilities to the parties, with appropriate capacity
        resourceFlowNodesData.resourceRequirementItems()
                .forEach(rri -> {
                    Long taskIdentifier = rri.getId();
                    Integer loadThisTaskResourceItem = resourceFlowQuery.workTaskTypeIdToLoadMap().get(rri.getWorkTaskTypeId());
                    totalTaskArea.getAndAdd(loadThisTaskResourceItem);
                    resourceFlowGraph.addTask(taskIdentifier, loadThisTaskResourceItem);
                    Predicate<ProviderRoleAvailability> providerRoleTypePredicate = providerRoleAvailability -> providerRoleAvailability.getProviderRole().getType().getId().equals(rri.getProviderRoleTypeId());
                    List<RelevantProviderRoleSuitability> relevantProviderRoleSuitabilities = rriIdToSuitabilityListMap.get(taskIdentifier);
                    if (relevantProviderRoleSuitabilities != null) {
                    relevantProviderRoleSuitabilities.forEach(suitability -> {
                        int capacity = longPartyMap.get(suitability.getPartyId()).getProviderRoleAvailabilities(providerRoleTypePredicate).size();
                        resourceFlowGraph.addTaskResourcePath(taskIdentifier, suitability.getPartyId(), capacity);
                    });
                    }
                });

        // Set the resource to sink capacity values
        longPartyMap.values().forEach(party -> {
            resourceFlowGraph.setMaxResourceCapacity(party.getId(), party.getProviderRoleAvailabilities().size());
        });

        // Run the computation
        double flowValue = resourceFlowGraph.computeMaxFlow();

        // Return the result
        return new ResourceFlowResponse(
                (int) Math.round(flowValue),
                totalTaskArea.get(),
                flowValue >= totalTaskArea.get()
        );
    }
}
