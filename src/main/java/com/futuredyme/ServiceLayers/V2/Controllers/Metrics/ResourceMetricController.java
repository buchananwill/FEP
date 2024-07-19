package com.futuredyme.ServiceLayers.V2.Controllers.Metrics;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.FullReportDto;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.FeasibilityReportService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/schedule")
public class ResourceMetricController {

    private final Logger logger = LoggerFactory.getLogger(ResourceMetricController.class);

    private final ScheduleService buildScheduleService;

    private final FeasibilityReportService feasibilityReportService;

    public ResourceMetricController(ScheduleService buildScheduleService, FeasibilityReportService feasibilityReportService) {
        this.buildScheduleService = buildScheduleService;
        this.feasibilityReportService = feasibilityReportService;
    }


    @PostMapping("/doBuild")
    public ResponseEntity<ScheduleDto> doBuild(@RequestParam Long cycleId, @RequestParam Boolean saveBuild) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(
                buildScheduleService.buildSchedule(cycleId, saveBuild)
                ),
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }
    @GetMapping("/{id}")
    public ResponseEntity<ScheduleDto> getSchedule(@PathVariable Long id) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(
                buildScheduleService.getSchedule(id)
                ),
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
