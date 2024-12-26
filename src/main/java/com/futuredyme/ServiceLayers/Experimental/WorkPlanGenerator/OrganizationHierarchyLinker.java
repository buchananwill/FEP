package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Entities.Party.Organization.Organization;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Links organizations into the appropriate hierarchy based on the graph type
 */
@Component
public class OrganizationHierarchyLinker {
    public void linkHierarchy(OrganizationNodes nodes) {
        WorkPlanGraphType graphType = determineGraphType(
                nodes.getAllOrganizations().size(),
                nodes.getIntermediateNodesCount()
        );

        switch (graphType) {
            case SINGLE_NODE -> handleSingleNode(nodes);
            case TWO_GENERATIONS -> linkTwoGenerations(nodes);
            case THREE_GENERATIONS -> linkThreeGenerations(nodes);
        }
    }

    private void handleSingleNode(OrganizationNodes nodes) {
        // Nothing to link for a single node
    }

    private void linkTwoGenerations(OrganizationNodes nodes) {
        nodes.getLeafNodes().forEach(leaf ->
                leaf.getClosureManager().attachToParent(nodes.getRootNode())
        );
    }

    private void linkThreeGenerations(OrganizationNodes nodes) {
        distributeLeafNodes(nodes);
        linkIntermediateNodesToRoot(nodes);
    }

    private void distributeLeafNodes(OrganizationNodes nodes) {
        int leafCount = nodes.getLeafNodes().size();
        List<Organization> leafNodes = nodes.getLeafNodes();
        Map<Long, List<Organization>> intermediateNodes = nodes.getIntermediateNodes();

        for (int i = 0; i < leafCount; i++) {
            Organization leaf = leafNodes.get(i);
            for (List<Organization> intermediateGroup : intermediateNodes.values()) {
                if (intermediateGroup.size() == 1) continue; // Skip potential root nodes

                int intermediateIndex = calculateIntermediateNodeIndex(
                        leafCount,
                        i,
                        intermediateGroup.size()
                );
                leaf.getClosureManager().attachToParent(intermediateGroup.get(intermediateIndex));
            }
        }
    }

    private void linkIntermediateNodesToRoot(OrganizationNodes nodes) {
        nodes.getIntermediateNodes().values().stream()
                .flatMap(List::stream)
                .filter(org -> !org.equals(nodes.getRootNode()))
                .forEach(org -> org.getClosureManager().attachToParent(nodes.getRootNode()));
    }

    private WorkPlanGraphType determineGraphType(int totalNodes, int nonLeafNodes) {
        if (totalNodes < 1) throw new IllegalArgumentException("Cannot create empty Work Plan graph");
        if (totalNodes == 1) return WorkPlanGraphType.SINGLE_NODE;
        if (nonLeafNodes == 1) return WorkPlanGraphType.TWO_GENERATIONS;
        return WorkPlanGraphType.THREE_GENERATIONS;
    }

    private int calculateIntermediateNodeIndex(int leafCount, int leafIndex, int intermediateCount) {
        return (int) Math.floor(((double) leafIndex / leafCount) * intermediateCount);
    }
}
