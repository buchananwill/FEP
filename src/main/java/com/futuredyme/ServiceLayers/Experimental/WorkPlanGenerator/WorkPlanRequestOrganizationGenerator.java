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
    private final WorkPlanRequestGraphAnalyzer workPlanRequestGraphAnalyzer;

    public WorkPlanRequestOrganizationGenerator(
            OrganizationNodeGenerator nodeGenerator,
            OrganizationSchemaAssigner schemaAssigner,
            OrganizationHierarchyLinker hierarchyLinker, WorkPlanRequestGraphAnalyzer workPlanRequestGraphAnalyzer) {
        this.nodeGenerator = nodeGenerator;
        this.schemaAssigner = schemaAssigner;
        this.hierarchyLinker = hierarchyLinker;
        this.workPlanRequestGraphAnalyzer = workPlanRequestGraphAnalyzer;
    }

    @Transactional
    public List<Long> generateWorkGroupOrganizations(
            WorkPlanRequest workPlanRequest,
            Long independentSchemaNodesRootId,
            Map<Long, SynchronizedWorkPlanRequest> rootNodeIdToRequestMap
    ) {
        // 1. Analyze requirements and determine graph structure

        RequestGraphRequirements graphRequirements = workPlanRequestGraphAnalyzer.analyze(
                workPlanRequest,
                rootNodeIdToRequestMap
        );

        // 2. Generate nodes based on requirements
        OrganizationNodes nodes = nodeGenerator.generateNodes(
                workPlanRequest,
                rootNodeIdToRequestMap,
                graphRequirements
        );

        // 3. Assign schemas
        schemaAssigner.assignSchemas(nodes, independentSchemaNodesRootId, rootNodeIdToRequestMap);

        // 4. Link hierarchy according to graph type
        hierarchyLinker.linkHierarchy(nodes, graphRequirements);

        return MappingFunctions.getIds(nodes.getAllOrganizations());
    }

    public void checkRootNodeName(WorkPlanRequest workPlanRequest) {
        nodeGenerator.checkRootNodeName(workPlanRequest);
    }
}

