package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Step 2: Assigns work schema nodes to the appropriate organizations
 */
@Component
public class OrganizationSchemaAssigner {
    public void assignSchemas(
            OrganizationNodes nodes,
            Long independentSchemaNodesRootId,
            Map<Long, SynchronizedWorkPlanRequest> rootNodeIdToRequestMap) {

        // Assign schemas to leaf nodes
        nodes.getLeafNodes().forEach(leaf ->
                new WorkSchemaNodeAssignment(leaf, independentSchemaNodesRootId)
        );

        // Assign schemas to intermediate nodes
        rootNodeIdToRequestMap.forEach((schemaId, request) -> {
            List<Organization> intermediateOrgs = nodes.getIntermediateNodes().get(schemaId);
            if (intermediateOrgs != null) {
                intermediateOrgs.forEach(org ->
                        new WorkSchemaNodeAssignment(org, schemaId)
                );
            }
        });
    }
}
