package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import org.springframework.transaction.annotation.Transactional;

public interface ScheduleBuilderBean {

    void createTaskQueue();

    /**
     * TODO: Could we add a parameter here for the ProviderRoleType??
     * */
    @Transactional(timeout = 1200)
    Boolean buildTimetableFromDatabase();

    void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkTaskTypeBandwidthLimitSource workTaskTypeBandwidthLimitSource);

    SchedulingWorkProjectSeriesCache getSchedulingCache();
}
