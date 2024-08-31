package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Dto.AutoBuildParametersDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

public interface ScheduleBuilderBean {

    int TWO_HOURS_IN_SECONDS = 7200;

    @NotNull
    ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getPartySuitabilityBandwidthGraph();

    TaskSourceBoxCache getTaskSourceBoxCache(Long cycleId);

    FeasibilityReport getFeasibilityReport(Long cycleId);

    /**
     * TODO: Could we add a parameter here for the ProviderRoleType??
     */
    @Transactional
    Schedule initializeSchedule(Long cycleId, AutoBuildParametersDto autoBuildParametersDto);

    @Transactional(timeout = TWO_HOURS_IN_SECONDS)
    void completeScheduling(ScheduleDto schedule);

    void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkTaskTypeBandwidthLimitSource workTaskTypeBandwidthLimitSource);

    SchedulingWorkProjectSeriesCache getSchedulingCache();


}
