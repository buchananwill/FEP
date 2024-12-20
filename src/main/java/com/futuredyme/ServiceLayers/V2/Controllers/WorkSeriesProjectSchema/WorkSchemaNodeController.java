package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.DataSummaries.WorkSchemaNodeRootTotalDeliveryAllocationRollupDto;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator.WorkPlanGeneratorService;
import com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator.WorkPlanRequest;
import com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator.WorkPlanResponse;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workSchemaNodes")
public class WorkSchemaNodeController {

    private final WorkSchemaNodeService workSchemaNodeService;
    private final WorkPlanGeneratorService workPlanGeneratorService;


    public WorkSchemaNodeController(WorkSchemaNodeService workSchemaNodeService, WorkPlanGeneratorService workPlanGeneratorService) {
        this.workSchemaNodeService = workSchemaNodeService;
        this.workPlanGeneratorService = workPlanGeneratorService;
    }


    @GetMapping("/rootNodesWithNoAssignments")
    public ResponseEntity<List<WorkSchemaNodeDto>> getRootNodesWithNoAssignments() {
        return ResponseEntity.ok(workSchemaNodeService.getDtoListWithSelfParentAndNoAssignment());
    }

    @GetMapping("/generateWorkPlan")
    public ResponseEntity<WorkPlanResponse> generateWorkPlanResponse(@RequestBody WorkPlanRequest workPlanRequest) {
        return ResponseEntity.ok(workPlanGeneratorService.generateWorkPlan(workPlanRequest));
    }

    @GetMapping("/rootRodesWithRollUps")
    public ResponseEntity<List<WorkSchemaNodeRootTotalDeliveryAllocationRollupDto>> getRootNodesWithRollUps() {
        return ResponseEntity.ok(workSchemaNodeService.getRootNodesWithRollUps());
    }

    @GetMapping("/manualDefinitions")
    public ResponseEntity<List<WorkSchemaNodeManualDefinitionDto>> getManualDefinitions() {
        return ResponseEntity.ok(workSchemaNodeService.getManualDefinitions());
    }

    @GetMapping("/autoCarouselGroupOptions")
    public ResponseEntity<List<AutoCarouselGroupOptionDto>> getAutoCarouselGroupOptions() {
        return ResponseEntity.ok(workSchemaNodeService.getAutoCarouselGroupOptions());
    }

    @PostMapping("/manualDefinitions")
    public ResponseEntity<Boolean> postManualDefinitions(@RequestBody List<WorkSchemaNodeManualDefinitionDto> manualDefinitionDtoList) {
        return ResponseEntity.ok(workSchemaNodeService.postManualDefinitions(manualDefinitionDtoList));
    }

    @PostMapping("/autoCarouselGroupOptions")
    public ResponseEntity<Boolean> postAutoCarouselGroupOptions(@RequestBody List<AutoCarouselGroupOptionDto> autoCarouselGroupOptionDtos) {
        return ResponseEntity.ok(workSchemaNodeService.postAutoCarouselGroupOptions(autoCarouselGroupOptionDtos));
    }

}
