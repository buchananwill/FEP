package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Dto.ScheduleDto;

public interface ScheduleBuilderBean {

    int TWO_HOURS_IN_SECONDS = 7200;

//    @Transactional(timeout = TWO_HOURS_IN_SECONDS)
    void attemptScheduling(ScheduleDto schedule);


}
