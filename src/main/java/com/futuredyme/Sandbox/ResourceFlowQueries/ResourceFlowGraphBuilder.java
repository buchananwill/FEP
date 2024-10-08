package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.EntityViews.Party.*;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTaskTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.ResourceRequirementItemRepository;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.Graph;
import org.jgrapht.alg.flow.EdmondsKarpMFImpl;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ResourceFlowGraphBuilder {

    private final ResourceRequirementItemRepository resourceRequirementItemRepository;
    private final ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository;
    private final RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository;
    private final IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository;

    public ResourceFlowGraphBuilder(ResourceRequirementItemRepository resourceRequirementItemRepository, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository,
                                    RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository,
                                    IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository) {
        this.resourceRequirementItemRepository = resourceRequirementItemRepository;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
        this.relevantProviderRoleSuitabilityRepository = relevantProviderRoleSuitabilityRepository;
        this.individualClassificationsOnProviderRoleSuitabilityRepository = individualClassificationsOnProviderRoleSuitabilityRepository;
    }

    @Transactional
    public ResourceFlowResponse buildGraph(ResourceFlowQuery query) {
        Map<Long, Integer> resourceFlowQuery = query.items();
        Graph<String, DefaultWeightedEdge> graph = new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);


        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems = individualClassificationsOnProviderRoleSuitabilityRepository.findByWorkTaskTypeIdIn(resourceFlowQuery.keySet());
        List<Long> rriIdList = MappingFunctions.listToOtherList(resourceRequirementItems, IndividualClassificationsOnProviderRoleSuitability::getResourceRequirementItemId);

        List<RelevantProviderRoleSuitability> byIdResourceRequirementItemIdIn = relevantProviderRoleSuitabilityRepository.findById_ResourceRequirementItemIdIn(rriIdList);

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
            Integer countForThisRri = resourceFlowQuery.get(queryItem.getWorkTaskTypeId());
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
