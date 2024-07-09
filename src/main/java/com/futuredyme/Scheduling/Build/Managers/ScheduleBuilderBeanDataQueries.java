package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.List;
import java.util.Set;

public class ScheduleBuilderBeanDataQueries implements BuildDataQueries{

    private final ScheduleBuilderBean scheduleBuilderBean;
    private final Long cycleId;

    @Override
    public Set<WorkProjectSeries> getWorkProjectSeriesSet() {
        return scheduleBuilderBean.getSchedulingCache().getWorkProjectSeriesSet();
    }

    public ScheduleBuilderBeanDataQueries(ScheduleBuilderBean scheduleBuilderBean, Long cycleId) {
        this.scheduleBuilderBean = scheduleBuilderBean;
        this.cycleId = cycleId;
    }

    @Override
    public List<NoOverlapDomainBox> getNoOverlapDomainBoxList() {
        return scheduleBuilderBean.getTaskSourceBoxCache(cycleId).getBoxList();
    }

    @Override
    public List<WorkSchemaNodeTaskSource> getTaskSourceList(NoOverlapDomainBox noOverlapDomainBox) {
        return scheduleBuilderBean.getTaskSourceBoxCache(cycleId).getTaskSourceList(noOverlapDomainBox);
    }

    @Override
    public FeasibilityReport getFeasibilityReport() {

        return scheduleBuilderBean.getFeasibilityReport(cycleId);
    }
}
