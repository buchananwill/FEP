package com.futuredyme.EducationScheduling.Build.Jank;

import org.springframework.transaction.annotation.Transactional;

public interface ScheduleBuilderBean {

    @Transactional(timeout = 1200)
    Boolean buildTimetableFromDatabase();

    void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkTaskTypeBandwidthLimitSource workTaskTypeBandwidthLimitSource);
}
