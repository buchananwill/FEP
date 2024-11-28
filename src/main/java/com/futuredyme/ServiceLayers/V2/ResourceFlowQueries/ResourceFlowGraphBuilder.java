package com.futuredyme.ServiceLayers.V2.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryMapRecord;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ResourceFlowGraphBuilder<T> implements ResourceFlowQueryHandler {

    private final Function<ResourceFlowQueryInterface, ResourceFlowNodesData<T>> inputDataSource;

    public ResourceFlowGraphBuilder(Function<ResourceFlowQueryInterface, ResourceFlowNodesData<T>> inputDataSource) {
        this.inputDataSource = inputDataSource;
    }

    @Override
    public @NotNull ResourceFlowResponse getResourceFlowResponse(ResourceFlowQueryInterface resourceFlowQuery) {
        ResourceFlowNodesData<T> resourceFlowNodesData = inputDataSource.apply(resourceFlowQuery);
        List<? extends ResourceRoleSuitability<T>> byIdResourceRequirementItemIdIn = resourceFlowNodesData.resourceRoleSuitabilities();
        List<? extends ResourceRequirementItemWithClassification<T>> resourceRequirementItems = resourceFlowNodesData.resourceRequirementItems();
        ResourceFlowGraphInterface resourceFlowGraph = new ResourceFlowGraph();
        Map<Long, List<ResourceRoleSuitability<T>>> longListMap = byIdResourceRequirementItemIdIn.stream().collect(Collectors.groupingBy(ResourceRoleSuitability::getResourceRequirementItemId));

        Set<Long> baseResourceIds = byIdResourceRequirementItemIdIn.stream().map(ResourceRoleSuitability::getBaseResourceId).collect(Collectors.toSet());

        // Add Resource nodes and edges from Resource nodes to Sink
        resourceFlowGraph.addResources(baseResourceIds);

        int totalResourcesRequired = 0;

        // Add RRI nodes and edges from Source to RRI nodes
        for (ResourceRequirementItemWithClassification<?> queryItem : resourceRequirementItems) {
            Integer countForThisRri = resourceFlowQuery.getLoad(queryItem.getWorkTaskTypeIndex());
            if (countForThisRri == 0) continue;
            resourceFlowGraph.addTask(queryItem.getResourceRequirementItemId(), countForThisRri);
            totalResourcesRequired += countForThisRri;

            // Connect Resource to suitable RRI nodes
            for (ResourceRoleSuitability<T> suitableResource : longListMap.getOrDefault(queryItem.getResourceRequirementItemId(), new ArrayList<>())) {
                resourceFlowGraph.addTaskResourcePath(queryItem.getResourceRequirementItemId(), suitableResource.getBaseResourceId());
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
