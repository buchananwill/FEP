package com.futuredyme.ServiceLayers.V2.Controllers.Schedules;

import com.futuredyme.Dto.DataSummaries.Feasibility.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.ClassificationType;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeAssignmentFeasibility;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.FeasibilityReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/schedule/feasibilityReport")
public class FeasibilityController extends AbstractCrudBatchController<FeasibilityReport, FeasibilityReportDto, Long> {

    private final Logger logger = LoggerFactory.getLogger(FeasibilityController.class);

    private final FeasibilityReportService feasibilityReportService;

    public FeasibilityController(FeasibilityReportService feasibilityReportService) {
        this.feasibilityReportService = feasibilityReportService;
    }

    @Override
    protected BaseBatchService<FeasibilityReport, FeasibilityReportDto, Long> getBatchingService() {
        return null;
    }

    @Override
    protected BaseService<FeasibilityReport, FeasibilityReportDto, Long> getBaseService() {
        return feasibilityReportService;
    }

    @PostMapping("/create")
    @Override
    public ResponseEntity<FeasibilityReportDto> createEntity(FeasibilityReportDto entityDto) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(feasibilityReportService.produceFeasibilityReport(entityDto.cycleId())),
                (e) -> {
                    logger.error("{}{}", e.getMessage(), Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }


    @GetMapping("/{feasibilityReportId}/fullReport")
    public ResponseEntity<FullReportDto> getFullReport(@PathVariable Long feasibilityReportId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(feasibilityReportService.getFullFeasibilityReport(feasibilityReportId)),
                (e) -> {
                    logger.error("{}{}", e.getMessage(), Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }

    @GetMapping("/{feasibilityReportId}/workSchemaNodeFeasibilities")
    public ResponseEntity<List<WorkSchemaNodeFeasibilityDto>> getWorkSchemaNodeFeasibilities(@PathVariable Long feasibilityReportId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(feasibilityReportService.getWorkSchemaNodeFeasibilities(feasibilityReportId)),
                (e) -> {
                    logger.error("{}{}", e.getMessage(), Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }
    @GetMapping("/{feasibilityReportId}/nodeAssignmentFeasibilities")
    public ResponseEntity<List<NodeAssignmentFeasibilityDto>> getNodeAssignmentFeasibilities(@PathVariable Long feasibilityReportId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(feasibilityReportService.getNodeAssignmentFeasibilities(feasibilityReportId)),
                (e) -> {
                    logger.error("{}{}", e.getMessage(), Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }
    @GetMapping("/{feasibilityReportId}/taskTypeClassifications")
    public ResponseEntity<List<TaskTypeClassificationDto>> getTaskTypeClassifications(@PathVariable Long feasibilityReportId, @RequestParam ClassificationType classificationType) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(feasibilityReportService.getTaskTypeClassifications(feasibilityReportId, classificationType)),
                (e) -> {
                    logger.error("{}{}", e.getMessage(), Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }

}
