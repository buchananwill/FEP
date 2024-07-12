package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import org.springframework.transaction.annotation.Transactional;

public interface ScheduleBuilderBean {

    WorkTaskTypeClassificationGraph getSuitabilityBandwidthGraph();

    void createTaskQueue(Long cycleId);

    TaskSourceBoxCache getTaskSourceBoxCache(Long cycleId);

    FeasibilityReport getFeasibilityReport(Long cycleId);

    /**
     * TODO: Could we add a parameter here for the ProviderRoleType??
     * */
    @Transactional(timeout = 1200)
    Boolean buildTimetableFromDatabase(Long cycleId, boolean saveBuild);

    void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkTaskTypeBandwidthLimitSource workTaskTypeBandwidthLimitSource);

    SchedulingWorkProjectSeriesCache getSchedulingCache();


}
