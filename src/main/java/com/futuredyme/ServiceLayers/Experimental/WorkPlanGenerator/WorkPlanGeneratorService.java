package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Dto.WorkPlanRequest;
import com.futuredyme.Dto.WorkPlanResponse;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationGraphService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeGraphService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkPlanGeneratorService {

    private final WorkPlanRequestSchemaNodeGenerator workPlanRequestSchemaNodeGenerator;
    private final WorkPlanRequestOrganizationGenerator workPlanRequestOrganizationGenerator;
    private final OrganizationGraphService organizationGraphService;
    private final WorkSchemaNodeGraphService workSchemaNodeGraphService;

    public WorkPlanGeneratorService(WorkPlanRequestSchemaNodeGenerator workPlanRequestSchemaNodeGenerator, WorkPlanRequestOrganizationGenerator workPlanRequestOrganizationGenerator, OrganizationGraphService organizationGraphService, WorkSchemaNodeGraphService workSchemaNodeGraphService) {
        this.workPlanRequestSchemaNodeGenerator = workPlanRequestSchemaNodeGenerator;
        this.workPlanRequestOrganizationGenerator = workPlanRequestOrganizationGenerator;
        this.organizationGraphService = organizationGraphService;
        this.workSchemaNodeGraphService = workSchemaNodeGraphService;
    }


    /**
     * TODO: Needs to be able to generate all the names up front and throw an error if any are duplicates
     * */
    public WorkPlanResponse generateWorkPlan(WorkPlanRequest workPlanRequest) {
        workPlanRequestSchemaNodeGenerator.checkNames(workPlanRequest);
        workPlanRequestOrganizationGenerator.checkRootNodeName(workPlanRequest);
        Long independentSchemaNodesRootId = workPlanRequestSchemaNodeGenerator.generateIndependentSchemaNodes(workPlanRequest.independentWorkSchemas(), workPlanRequest.planName());
        Map<Long, ParallelWorkPlanRequest> rootNodeIdToRequestMap = workPlanRequestSchemaNodeGenerator.generateParallelWorkPlans(workPlanRequest.repeatCountToParallelWorkPlanRequests().values());
        List<Long> organizationIdList = workPlanRequestOrganizationGenerator.generateWorkGroupOrganizations(workPlanRequest, independentSchemaNodesRootId, rootNodeIdToRequestMap);
        GraphDto<OrganizationDto> graph = organizationGraphService.getGraph(organizationIdList);
        List<Long> workSchemaRootNodes = new ArrayList<>(rootNodeIdToRequestMap.keySet());
        workSchemaRootNodes.add(independentSchemaNodesRootId);
        Map<Long, GenericNestedDto<WorkSchemaNodeDto>> idToRootNodeMap = workSchemaNodeGraphService.getNestedEntityTreeList(workSchemaRootNodes).stream().collect(Collectors.toMap(
                dto -> dto.data().getId(),
                Function.identity()
        ));

        return new WorkPlanResponse(graph, idToRootNodeMap);
    }



}
