package com.futuredyme.ServiceLayers.V2.Controllers.Metrics;

import com.futuredyme.Dto.DataSummaries.ProjectionClassificationValidationGraph;
import com.futuredyme.Dto.DataSummaries.WorkTaskTypeProjection;
import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.FullReportDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Services.Metrics.FeasibilityReportService;
import com.futuredyme.ServiceLayers.V2.Services.Metrics.ProviderRoleResourceMetricService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/resourceMetrics")
public class ResourceMetricController {

    private final Logger logger = LoggerFactory.getLogger(ResourceMetricController.class);

    private final ProviderRoleResourceMetricService providerRoleResourceMetricService;

    private final FeasibilityReportService feasibilityReportService;

    public ResourceMetricController(ProviderRoleResourceMetricService providerRoleResourceMetricService, FeasibilityReportService feasibilityReportService) {
        this.providerRoleResourceMetricService = providerRoleResourceMetricService;
        this.feasibilityReportService = feasibilityReportService;
    }

    @GetMapping("/workTaskTypeProjection")
    public ResponseEntity<List<WorkTaskTypeProjection>> getWorkTaskTypeProjectionList(@RequestParam Long cycleId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(providerRoleResourceMetricService.generatePreparedBuild(cycleId)),
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }

    @GetMapping("/bandwidthGraph")
    public ResponseEntity<ProjectionClassificationValidationGraph> buildBandwidthGraph(@RequestParam Long providerRoleTypeId, @RequestParam Long cycleId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> {
                    return ResponseEntity.ok(providerRoleResourceMetricService.buildBandwidthGraph(cycleId));

                },
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }

    @PostMapping("/doBuild")
    public ResponseEntity<String> doBuild(@RequestParam Long cycleId, @RequestParam Boolean saveBuild) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> {
                    providerRoleResourceMetricService.buildSchedule(cycleId, saveBuild);
                    return ResponseEntity.ok("Success!");

                },
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }

    @PostMapping("/feasibilityReport")
    public ResponseEntity<FeasibilityReportDto> createFeasibilityReport(@RequestParam Long cycleId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(feasibilityReportService.produceFeasibilityReport(cycleId)),
                (e) -> {
                    logger.error("{}{}", e.getMessage(), Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }
    @GetMapping("/feasibilityReport/{feasibilityReportId}")
    public ResponseEntity<FullReportDto> getFeasibilityReport(@PathVariable Long feasibilityReportId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(feasibilityReportService.getFullFeasibilityReport(feasibilityReportId)),
                (e) -> {
                    logger.error("{}{}", e.getMessage(), Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }


}
