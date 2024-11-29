package com.futuredyme.ServiceLayers.V2.Controllers.Schedules;

import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Dto.ScheduleParametersDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Services.ScheduleBom.ScheduleBomService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/schedule")
public class ScheduleController  {
    private final Logger logger = LoggerFactory.getLogger(ScheduleController.class);
    private final ScheduleService scheduleService;
    private final ScheduleBomService scheduleBomService;

    public ScheduleController(ScheduleService scheduleService, ScheduleBomService scheduleBomService) {
        this.scheduleService = scheduleService;
        this.scheduleBomService = scheduleBomService;
    }

    @GetMapping("/bom/{cycleId}")
    public ResponseEntity<ScheduleBom> getScheduleBom(@PathVariable Long cycleId) {
        return ResponseEntity.ok(scheduleBomService.getScheduleBom(cycleId));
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

}
