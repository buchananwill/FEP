package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.ServiceLayers.Repositories.ScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduleService.class);



    private final SingletonBuildManager singletonBuildManager;

    private final ScheduleRepository scheduleRepository;

    public ScheduleService(SingletonBuildManager singletonBuildManager, ScheduleRepository scheduleRepository) {
        this.singletonBuildManager = singletonBuildManager;
        this.scheduleRepository = scheduleRepository;
    }


    public ScheduleDto buildSchedule(Long cycleId, Boolean saveBuild) {
        return singletonBuildManager.doBuild(cycleId, saveBuild);
    }

    public ScheduleDto getSchedule(Long id) {
        return scheduleRepository.findById(id).orElseThrow().convertToDto();
    }


}
