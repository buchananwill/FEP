package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Entities.Party.Organization.Organization;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Data structure to hold all generated organization nodes
 */
@Getter
public class OrganizationNodes {
    private final List<Organization> leafNodes;
    private final Map<Long, List<Organization>> intermediateNodes;
    private final Organization rootNode;

    public OrganizationNodes(
            List<Organization> leafNodes,
            Map<Long, List<Organization>> intermediateNodes,
            Organization rootNode) {
        this.leafNodes = leafNodes;
        this.intermediateNodes = intermediateNodes;
        this.rootNode = rootNode;
    }

    public List<Organization> getAllOrganizations() {
        List<Organization> allOrgs = new ArrayList<>(leafNodes);
        intermediateNodes.values().forEach(allOrgs::addAll);
        allOrgs.add(rootNode);
        return allOrgs;
    }

    public int getIntermediateNodesCount() {
        return intermediateNodes.values().stream()
                .mapToInt(List::size)
                .sum();
    }
}
