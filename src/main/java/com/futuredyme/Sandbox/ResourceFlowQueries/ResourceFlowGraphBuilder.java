package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.Graph;
import org.jgrapht.alg.flow.EdmondsKarpMFImpl;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.time.Duration;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ResourceFlowGraphBuilder {

    private final Function<ResourceFlowQuery, ResourceFlowInputData> inputDataSource;

    public ResourceFlowGraphBuilder(Function<ResourceFlowQuery, ResourceFlowInputData> inputDataSource) {
        this.inputDataSource = inputDataSource;
    }

    public @NotNull ResourceFlowResponse getResourceFlowResponse(ResourceFlowQuery resourceFlowQuery) {
        Map<Long, Integer> queryTargets = resourceFlowQuery.items();
        ResourceFlowInputData resourceFlowInputData = inputDataSource.apply(resourceFlowQuery);
        List<RelevantProviderRoleSuitability> relevantProviderRoleSuitabilities = resourceFlowInputData.byIdResourceRequirementItemIdIn();
        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems = resourceFlowInputData.resourceRequirementItems();
        Map<Long, IndividualClassificationsOnProviderRoleSuitability> longIndividualClassificationsOnProviderRoleSuitabilityMap = MappingFunctions.mapIdsToEntities(resourceRequirementItems);
        Map<Long, List<IndividualClassificationsOnProviderRoleSuitability>> classificationSets = resourceRequirementItems.stream().collect(Collectors.groupingBy(IndividualClassificationsOnProviderRoleSuitability::getClassificationSetId));
        Map<Long, Integer> classifcationSetIdToRequirementSumMap = classificationSets.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(IndividualClassificationsOnProviderRoleSuitability::getWorkTaskTypeId).mapToInt(queryTargets::get).sum()));
        LocalTime start = LocalTime.now();
        Graph<String, DefaultWeightedEdge> graph = new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);
        Map<Long, List<RelevantProviderRoleSuitability>> longListMap = relevantProviderRoleSuitabilities.stream().collect(Collectors.groupingBy(RelevantProviderRoleSuitability::getResourceRequirementItemId));

        Map<Long, List<RelevantProviderRoleSuitability>> partyIdsToSuitabilities = relevantProviderRoleSuitabilities.stream().collect(Collectors.groupingBy(RelevantProviderRoleSuitability::getPartyId));

        // Create Source and Sink nodes
        graph.addVertex("Source");
        graph.addVertex("Sink");


        int totalResourcesRequired = 0;

        // Add RRI nodes and edges from Source to RRI nodes
        for (Map.Entry<Long, Integer> queryItem : classifcationSetIdToRequirementSumMap.entrySet()) {
            String rriNode = getRriNodeKey(queryItem.getKey());
            graph.addVertex(rriNode);
            graph.addEdge("Source", rriNode);
            Integer countForThisRri = queryItem.getValue();
            totalResourcesRequired += countForThisRri;
            graph.setEdgeWeight("Source", rriNode, countForThisRri);
        }

        // Add Resource nodes and edges from Resource nodes to Sink
        for (Map.Entry<Long, List<RelevantProviderRoleSuitability>> resource : partyIdsToSuitabilities.entrySet()) {
            String resourceNode = getResourceNodeId(resource.getKey());
            graph.addVertex(resourceNode);
            graph.addEdge(resourceNode, "Sink");
            graph.setEdgeWeight(resourceNode, "Sink", 1);

            Set<Long> connectedClassifications = new HashSet<>();
            // Connect Resource to suitable RRI nodes
            for (RelevantProviderRoleSuitability suitableResource : resource.getValue()) {
                Long classificationSetId = longIndividualClassificationsOnProviderRoleSuitabilityMap.get(suitableResource.getResourceRequirementItemId()).getClassificationSetId();
                if (connectedClassifications.contains(classificationSetId)) continue;
                connectedClassifications.add(classificationSetId);
                String rriNodeKey = getRriNodeKey(classificationSetId);
                graph.addEdge(rriNodeKey, resourceNode);
                graph.setEdgeWeight(rriNodeKey, resourceNode, 1);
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

    private static @NotNull String getRriNodeKey(Long aLong) {
        return "RRI_" + aLong;
    }

    private static @NotNull String getRequirementItemId(Identifiable<?> queryItem) {
        return "RRI_" + queryItem.getId();
    }

    private static @NotNull String getResourceNodeId(Long resourceId) {
        return "Resource_" + resourceId;
    }
}
