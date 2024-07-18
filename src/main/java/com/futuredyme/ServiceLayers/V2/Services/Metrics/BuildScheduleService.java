package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Entities.Calendar.ScheduleDto;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BuildScheduleService {

    private static final Logger logger = LoggerFactory.getLogger(BuildScheduleService.class);

    private final SingletonBuildManager singletonBuildManager;

    public BuildScheduleService(SingletonBuildManager singletonBuildManager) {
        this.singletonBuildManager = singletonBuildManager;
    }

    @Transactional
    public ScheduleDto buildSchedule(Long cycleId, Boolean saveBuild) {
        return singletonBuildManager.doBuild(cycleId, saveBuild);
    }


}
