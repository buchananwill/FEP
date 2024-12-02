package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Dto.ScheduleParametersDto;
import com.futuredyme.Entities.Schedule.AutoBuildParameters;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.ServiceLayers.Repositories.ScheduleRepository;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ScheduleInitializer {


    private final ScheduleRepository scheduleRepository;
    private final CycleService cycleService;

    public ScheduleInitializer(ScheduleRepository scheduleRepository, CycleService cycleService) {
        this.scheduleRepository = scheduleRepository;
        this.cycleService = cycleService;
    }

    @Transactional
    public ScheduleDto initializeSchedule(Long cycleId, ScheduleParametersDto autoBuildParametersDto) {
        return initializeScheduleForBuild(cycleId, autoBuildParametersDto).convertToDto();
    }

    private Schedule initializeScheduleForBuild(Long cycleId, ScheduleParametersDto scheduleParametersDto) {
        Cycle cycle = getCycle(cycleId);
        Schedule schedule = getSchedule(cycle);
        schedule.setAutoBuildParameters(new AutoBuildParameters(scheduleParametersDto.autoBuildParametersDto()));
        schedule.addCostParameters(scheduleParametersDto.costParameters());
        return scheduleRepository.saveAndFlush(schedule);
    }

    private Cycle getCycle(Long cycleId) {
        return cycleService.getEntityById(cycleId);
    }


    private @NotNull Schedule getSchedule(Cycle cycle) {
        return new Schedule(cycle);
    }
}
