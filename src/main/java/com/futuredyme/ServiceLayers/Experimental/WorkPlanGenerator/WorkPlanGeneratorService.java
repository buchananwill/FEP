package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class WorkPlanGeneratorService {

    private final WorkPlanRequestSchemaNodeGenerator workPlanRequestSchemaNodeGenerator;

    public WorkPlanGeneratorService(WorkPlanRequestSchemaNodeGenerator workPlanRequestSchemaNodeGenerator) {
        this.workPlanRequestSchemaNodeGenerator = workPlanRequestSchemaNodeGenerator;
    }


    public WorkPlanResponse generateWorkPlan(WorkPlanRequest workPlanRequest) {
        Long independentSchemaNodesRootId = workPlanRequestSchemaNodeGenerator.generateIndependentSchemaNodes(workPlanRequest.independentWorkSchemas(), workPlanRequest.planName());
        Map<Long, ParallelWorkPlanRequest> rootNodeIdToRequestMap = workPlanRequestSchemaNodeGenerator.generateParallelWorkPlans(workPlanRequest.parallelWorkPlanRequests());
//        List<Long> organizationIdList =

        return  new WorkPlanResponse(null, null);
    }



}
