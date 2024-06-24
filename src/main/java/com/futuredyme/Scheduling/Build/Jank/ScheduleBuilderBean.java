package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Scheduling.Cache.WorkProjectSeriesCache;
import org.springframework.transaction.annotation.Transactional;

public interface ScheduleBuilderBean {

    @Transactional(timeout = 1200)
    Boolean buildTimetableFromDatabase();

    void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkTaskTypeBandwidthLimitSource workTaskTypeBandwidthLimitSource);

    WorkProjectSeriesCache getSchedulingCache();
}
