package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitabilityId;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.Graph;
import org.jgrapht.alg.flow.EdmondsKarpMFImpl;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ResourceFlowGraphBuilder implements ResourceFlowQueryHandler {

    private final Function<ResourceFlowQuery, ResourceFlowInputData> inputDataSource;

    public ResourceFlowGraphBuilder(Function<ResourceFlowQuery, ResourceFlowInputData> inputDataSource) {
        this.inputDataSource = inputDataSource;
    }

    @Override
    public @NotNull ResourceFlowResponse getResourceFlowResponse(ResourceFlowQuery resourceFlowQuery) {
        Map<Long, Integer> queryTargets = resourceFlowQuery.items();
        ResourceFlowInputData resourceFlowInputData = inputDataSource.apply(resourceFlowQuery);
        List<RelevantProviderRoleSuitability> byIdResourceRequirementItemIdIn = resourceFlowInputData.byIdResourceRequirementItemIdIn();
        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems = resourceFlowInputData.resourceRequirementItems();
        LocalTime start = LocalTime.now();
        Graph<String, DefaultWeightedEdge> graph = new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);
        Map<Long, List<RelevantProviderRoleSuitability>> longListMap = byIdResourceRequirementItemIdIn.stream().collect(Collectors.groupingBy(RelevantProviderRoleSuitability::getResourceRequirementItemId));

        Set<Long> partyIds = byIdResourceRequirementItemIdIn.stream().map(RelevantProviderRoleSuitability::getId).map(RelevantProviderRoleSuitabilityId::getPartyId).collect(Collectors.toSet());

        // Create Source and Sink nodes
        graph.addVertex("Source");
        graph.addVertex("Sink");

        // Add Resource nodes and edges from Resource nodes to Sink
        for (Long resource : partyIds) {
            String resourceNode = getResourceNodeId(resource);
            graph.addVertex(resourceNode);
            graph.addEdge(resourceNode, "Sink");
            graph.setEdgeWeight(resourceNode, "Sink", 1);

        }

        int totalResourcesRequired = 0;

        // Add RRI nodes and edges from Source to RRI nodes
        for (IndividualClassificationsOnProviderRoleSuitability queryItem : resourceRequirementItems) {
            String rriNode = getRequirementItemId(queryItem);
            graph.addVertex(rriNode);
            graph.addEdge("Source", rriNode);
            Integer countForThisRri = queryTargets.get(queryItem.getWorkTaskTypeId());
            totalResourcesRequired += countForThisRri;
            graph.setEdgeWeight("Source", rriNode, countForThisRri);

            // Connect Resource to suitable RRI nodes
            for (RelevantProviderRoleSuitability suitableResource : longListMap.getOrDefault(queryItem.getId(), new ArrayList<>())) {
                String resourceNodeId = getResourceNodeId(suitableResource.getPartyId());
                graph.addEdge(rriNode, resourceNodeId);
                graph.setEdgeWeight(rriNode, resourceNodeId, 1);
            }
        }

// Compute maximum flow using a library algorithm like Edmonds-Karp
        EdmondsKarpMFImpl<String, DefaultWeightedEdge> maxFlow = new EdmondsKarpMFImpl<>(graph);
        double flowValue = maxFlow.calculateMaximumFlow("Source", "Sink");

        if (flowValue == totalResourcesRequired) {
            System.out.println("Success");
        } else {
            System.out.println("Failure");
        }
        LocalTime end = LocalTime.now();

        System.out.println(Duration.between(start, end).toNanos());

        return new ResourceFlowResponse(
                (int) Math.round(flowValue),
                totalResourcesRequired,
                flowValue >= totalResourcesRequired
        );
    }

    private static @NotNull String getRequirementItemId(Identifiable<?> queryItem) {
        return "RRI_" + queryItem.getId();
    }

    private static @NotNull String getResourceNodeId(Long resourceId) {
        return "Resource_" + resourceId;
    }
}
