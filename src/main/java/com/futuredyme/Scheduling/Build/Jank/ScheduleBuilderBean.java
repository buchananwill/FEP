package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import org.springframework.transaction.annotation.Transactional;

public interface ScheduleBuilderBean {

    void createTaskQueue(Long cycleId);

    TaskSourceBoxCache getTaskSourceBoxCache(Long cycleId);

    FeasibilityReport getFeasibilityReport();

    /**
     * TODO: Could we add a parameter here for the ProviderRoleType??
     * */
    @Transactional(timeout = 1200)
    Boolean buildTimetableFromDatabase(Long cycleId);

    void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkTaskTypeBandwidthLimitSource workTaskTypeBandwidthLimitSource);

    SchedulingWorkProjectSeriesCache getSchedulingCache();


    TaskSourceBoxCache getTaskSourceBoxCache();
}
