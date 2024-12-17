package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingLiveState;
import com.futuredyme.Scheduling.Cache.WorkTaskTypeClassificationBasedCache;

public interface ScheduleBuilderBean {

    int TWO_HOURS_IN_SECONDS = 7200;

    TaskSourceBoxCache getTaskSourceBoxCache(ScheduleDto scheduleDto, WorkTaskTypeClassificationBasedCache typeClassificationBasedCache);

//    @Transactional(timeout = TWO_HOURS_IN_SECONDS)
    void completeScheduling(ScheduleDto schedule);

    SchedulingLiveState getSchedulingCache();


}
