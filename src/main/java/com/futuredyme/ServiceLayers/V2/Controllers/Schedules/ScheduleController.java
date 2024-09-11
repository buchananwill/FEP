package com.futuredyme.ServiceLayers.V2.Controllers.Schedules;

import com.futuredyme.Dto.AutoBuildParametersDto;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Dto.ScheduleParametersDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/schedule")
public class ScheduleController extends AbstractCrudBatchController<Schedule, ScheduleDto, Long> {
    private final Logger logger = LoggerFactory.getLogger(ScheduleController.class);
    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @Override
    protected BaseService<Schedule, ScheduleDto, Long> getBaseService() {
        return scheduleService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping("/costParameterList")
    public ResponseEntity<List<String>> getCostParameterList() {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(
                        scheduleService.getCostParameterList()
                ),
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }

    @PostMapping("/doBuild")
    public ResponseEntity<ScheduleDto> doBuild(@RequestParam Long cycleId, @RequestBody ScheduleParametersDto scheduleParametersDto) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(
                scheduleService.buildSchedule(cycleId, scheduleParametersDto)
                ),
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }


    @Override
    protected BaseBatchService<Schedule, ScheduleDto, Long> getBatchingService() {
        return null;
    }
}
