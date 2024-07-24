package com.futuredyme.ServiceLayers.V2.Controllers.Schedules;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.FullReportDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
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
}
