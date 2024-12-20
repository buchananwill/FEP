package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class WorkPlanGeneratorService {

    private final WorkPlanRequestSchemaNodeGenerator workPlanRequestSchemaNodeGenerator;
    private final WorkPlanRequestOrganizationGenerator workPlanRequestOrganizationGenerator;

    public WorkPlanGeneratorService(WorkPlanRequestSchemaNodeGenerator workPlanRequestSchemaNodeGenerator, WorkPlanRequestOrganizationGenerator workPlanRequestOrganizationGenerator) {
        this.workPlanRequestSchemaNodeGenerator = workPlanRequestSchemaNodeGenerator;
        this.workPlanRequestOrganizationGenerator = workPlanRequestOrganizationGenerator;
    }


    public WorkPlanResponse generateWorkPlan(WorkPlanRequest workPlanRequest) {
        Long independentSchemaNodesRootId = workPlanRequestSchemaNodeGenerator.generateIndependentSchemaNodes(workPlanRequest.independentWorkSchemas(), workPlanRequest.planName());
        Map<Long, ParallelWorkPlanRequest> rootNodeIdToRequestMap = workPlanRequestSchemaNodeGenerator.generateParallelWorkPlans(workPlanRequest.repeatCountToParallelWorkPlanRequests().values());
        List<Long> organizationIdList = workPlanRequestOrganizationGenerator.generateWorkGroupOrganizations(workPlanRequest, independentSchemaNodesRootId, rootNodeIdToRequestMap);

        return  new WorkPlanResponse(null, null);
    }



}
