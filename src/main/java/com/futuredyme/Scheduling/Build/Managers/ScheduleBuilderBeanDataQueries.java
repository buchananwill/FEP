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

    @Override
    public Set<WorkProjectSeries> getWorkProjectSeriesSet() {
        return scheduleBuilderBean.getSchedulingCache().getWorkProjectSeriesSet();
    }

    public ScheduleBuilderBeanDataQueries(ScheduleBuilderBean scheduleBuilderBean) {
        this.scheduleBuilderBean = scheduleBuilderBean;
    }

    @Override
    public List<NoOverlapDomainBox> getNoOverlapDomainBoxList() {
        return scheduleBuilderBean.getTaskSourceBoxCache().getBoxList();
    }

    @Override
    public List<WorkSchemaNodeTaskSource> getTaskSourceList(NoOverlapDomainBox noOverlapDomainBox) {
        return scheduleBuilderBean.getTaskSourceBoxCache().getTaskSourceList(noOverlapDomainBox);
    }

    @Override
    public FeasibilityReport getFeasibilityReport(Long cycleId) {

        return scheduleBuilderBean.getFeasibilityReport(cycleId);
    }
}
