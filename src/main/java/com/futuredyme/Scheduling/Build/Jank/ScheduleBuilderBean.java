package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Calendar.ScheduleDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

public interface ScheduleBuilderBean {

    @NotNull
    ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getPartySuitabilityBandwidthGraph();

    TaskSourceBoxCache getTaskSourceBoxCache(Long cycleId);

    FeasibilityReport getFeasibilityReport(Long cycleId);

    /**
     * TODO: Could we add a parameter here for the ProviderRoleType??
     */
    @Transactional
    Schedule initializeSchedule(Long cycleId, boolean saveBuild);

    @Transactional(timeout = 1200)
    void completeScheduling(ScheduleDto schedule, boolean saveBuild);

    void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkTaskTypeBandwidthLimitSource workTaskTypeBandwidthLimitSource);

    SchedulingWorkProjectSeriesCache getSchedulingCache();


}
