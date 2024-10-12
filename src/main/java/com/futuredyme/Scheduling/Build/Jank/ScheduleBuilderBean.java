package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Dto.ScheduleParametersDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import org.springframework.transaction.annotation.Transactional;

public interface ScheduleBuilderBean {

    int TWO_HOURS_IN_SECONDS = 7200;

    TaskSourceBoxCache getTaskSourceBoxCache(Long cycleId);

    /**
     * TODO: Could we add a parameter here for the ProviderRoleType??
     */
    @Transactional
    Schedule initializeSchedule(Long cycleId, ScheduleParametersDto autoBuildParametersDto);

    @Transactional(timeout = TWO_HOURS_IN_SECONDS)
    void completeScheduling(ScheduleDto schedule);

    SchedulingWorkProjectSeriesCache getSchedulingCache();


}
