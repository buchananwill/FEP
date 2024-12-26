package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Dto.WorkPlanRequest;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Component
public class WorkPlanRequestOrganizationGenerator {
    private final OrganizationNodeGenerator nodeGenerator;
    private final OrganizationSchemaAssigner schemaAssigner;
    private final OrganizationHierarchyLinker hierarchyLinker;

    public WorkPlanRequestOrganizationGenerator(
            OrganizationNodeGenerator nodeGenerator,
            OrganizationSchemaAssigner schemaAssigner,
            OrganizationHierarchyLinker hierarchyLinker) {
        this.nodeGenerator = nodeGenerator;
        this.schemaAssigner = schemaAssigner;
        this.hierarchyLinker = hierarchyLinker;
    }

    @Transactional
    public List<Long> generateWorkGroupOrganizations(
            WorkPlanRequest workPlanRequest,
            Long independentSchemaNodesRootId,
            Map<Long, SynchronizedWorkPlanRequest> rootNodeIdToRequestMap
    ) {
        // 1. Generate all required organization nodes
        OrganizationNodes nodes = nodeGenerator.generateNodes(workPlanRequest, rootNodeIdToRequestMap);

        // 2. Assign schema nodes to organizations
        schemaAssigner.assignSchemas(nodes, independentSchemaNodesRootId, rootNodeIdToRequestMap);

        // 3. Link organizations into hierarchy
        hierarchyLinker.linkHierarchy(nodes);

        return MappingFunctions.getIds(nodes.getAllOrganizations());
    }

    public void checkRootNodeName(WorkPlanRequest workPlanRequest) {
        nodeGenerator.checkRootNodeName(workPlanRequest);
    }
}

