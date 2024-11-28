package com.futuredyme.ServiceLayers.V2.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryMapRecord;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Entities.Roles.ResourceWithAvailability;
import com.futuredyme.EntityViews.ResourceRoleSuitability;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class DynamicCapacityGraphBuilder<T> {


    private final ResourceFlowQueryInterface resourceFlowQuery;
    private final ResourceFlowNodesData<T> resourceFlowNodesData;
    private final Map<Long, ? extends ResourceWithAvailability<T>> longPartyMap;

    public DynamicCapacityGraphBuilder(ResourceFlowQueryMapRecord resourceFlowQuery, ResourceFlowNodesData<T> resourceFlowNodesData, Map<Long, ? extends ResourceWithAvailability<T>> idToResourceMap) {

        this.resourceFlowQuery = resourceFlowQuery;
        this.resourceFlowNodesData = resourceFlowNodesData;
        this.longPartyMap = idToResourceMap;
    }

    public ResourceFlowResponse computeFlowTest() {
        ResourceFlowGraph resourceFlowGraph = new ResourceFlowGraph();
        // Add the parties as resources
        resourceFlowGraph.addResources(longPartyMap.keySet());

        // Prepare the suitability connection map
        Map<Long, List<ResourceRoleSuitability<T>>> rriIdToSuitabilityListMap = resourceFlowNodesData.resourceRoleSuitabilities().stream().collect(Collectors.groupingBy(ResourceRoleSuitability::getResourceRequirementItemId));

        AtomicInteger totalTaskArea = new AtomicInteger();

        // Add the tasks and connected via the suitabilities to the parties, with appropriate capacity
        resourceFlowNodesData.resourceRequirementItems()
                .forEach(rri -> {
                    Long taskIdentifier = rri.getResourceRequirementItemId();
                    Integer loadThisTaskResourceItem = resourceFlowQuery.getLoad(rri.getWorkTaskTypeIndex());
                    totalTaskArea.getAndAdd(loadThisTaskResourceItem);
                    resourceFlowGraph.addTask(taskIdentifier, loadThisTaskResourceItem);
                    List<ResourceRoleSuitability<T>> resourceRoleSuitabilities = rriIdToSuitabilityListMap.get(taskIdentifier);
                    if (resourceRoleSuitabilities != null) {
                    resourceRoleSuitabilities.forEach(suitability -> {
                        int capacity = longPartyMap.get(suitability.getBaseResourceId()).getRoleAvailabilities(rri).size();
                        resourceFlowGraph.addTaskResourcePath(taskIdentifier, suitability.getBaseResourceId(), capacity);
                    });
                    }
                });

        // Set the resource to sink capacity values
        longPartyMap.values().forEach(party -> {
            resourceFlowGraph.setMaxResourceCapacity(party.getId(), party.getRoleAvailabilities().size());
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
