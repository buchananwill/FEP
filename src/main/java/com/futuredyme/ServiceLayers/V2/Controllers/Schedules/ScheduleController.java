package com.futuredyme.ServiceLayers.V2.Controllers.Schedules;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.FullReportDto;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.FeasibilityReportService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/schedule")
public class ScheduleController extends AbstractCrudBatchController<Schedule, ScheduleDto, Long> {
    private final Logger logger = LoggerFactory.getLogger(ScheduleController.class);
    private final ScheduleService scheduleService;
    private final FeasibilityReportService feasibilityReportService;

    public ScheduleController(ScheduleService scheduleService, FeasibilityReportService feasibilityReportService) {
        this.scheduleService = scheduleService;
        this.feasibilityReportService = feasibilityReportService;
    }

    @Override
    protected BaseService<Schedule, ScheduleDto, Long> getBaseService() {
        return scheduleService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PostMapping("/doBuild")
    public ResponseEntity<ScheduleDto> doBuild(@RequestParam Long cycleId, @RequestParam Boolean saveBuild) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(
                scheduleService.buildSchedule(cycleId, saveBuild)
                ),
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }
//    @GetMapping("/{id}")
//    public ResponseEntity<ScheduleDto> getSchedule(@PathVariable Long id) {
//        return AbstractCrudController.processResponseWithErrorHandling(
//                () -> ResponseEntity.ok(
//                scheduleService.getSchedule(id)
//                ),
//                (e) -> {
//                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
//                    return ResponseEntity.badRequest().build();
//                }
//        );
//    }




    @Override
    protected BaseBatchService<Schedule, ScheduleDto, Long> getBatchingService() {
        return null;
    }
}
