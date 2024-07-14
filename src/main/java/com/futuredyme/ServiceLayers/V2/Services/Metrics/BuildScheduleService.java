package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class BuildScheduleService {

    private static final Logger logger = LoggerFactory.getLogger(BuildScheduleService.class);

    private final SingletonBuildManager singletonBuildManager;

    public BuildScheduleService(SingletonBuildManager singletonBuildManager) {
        this.singletonBuildManager = singletonBuildManager;
    }

    public void buildSchedule(Long cycleId, Boolean saveBuild) {
        singletonBuildManager.doBuild(cycleId, saveBuild);
    }


}
