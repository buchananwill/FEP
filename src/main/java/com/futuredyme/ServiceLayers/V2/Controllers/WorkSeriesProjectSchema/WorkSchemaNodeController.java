package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Dto.DataSummaries.WorkSchemaNodeRootTotalDeliveryAllocationRollupDto;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workSchemaNodes")
public class WorkSchemaNodeController extends AbstractCrudBatchController<WorkSchemaNode, WorkSchemaNodeDto, Long> {

    private final WorkSchemaNodeService workSchemaNodeService;

    private final WorkSchemaNodeBatchService workSchemaNodeBatchService;

    private static final Logger logger = LoggerFactory.getLogger(WorkSchemaNodeController.class);

    @Override
    protected Logger getLogger() {
        return logger;
    }

    public WorkSchemaNodeController(WorkSchemaNodeService workSchemaNodeService, WorkSchemaNodeBatchService workSchemaNodeBatchService) {
        this.workSchemaNodeService = workSchemaNodeService;
        this.workSchemaNodeBatchService = workSchemaNodeBatchService;
    }

    @Override
    protected BaseBatchService<WorkSchemaNode, WorkSchemaNodeDto, Long> getBatchingService() {
        return workSchemaNodeBatchService;
    }

    @Override
    protected BaseService<WorkSchemaNode, WorkSchemaNodeDto, Long> getBaseService() {
        return workSchemaNodeService;
    }

    @GetMapping("/rootNodesWithNoAssignments")
    public ResponseEntity<List<WorkSchemaNodeDto>> getRootNodesWithNoAssignments() {
        return ResponseEntity.ok(workSchemaNodeService.getDtoListWithSelfParentAndNoAssignment());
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
    public ResponseEntity<List<AutoCarouselGroupOptionDto>> postAutoCarouselGroupOptions(@RequestBody List<AutoCarouselGroupOptionDto> autoCarouselGroupOptionDtos) {
        return ResponseEntity.ok(workSchemaNodeService.postAutoCarouselGroupOptions(autoCarouselGroupOptionDtos));
    }

}
