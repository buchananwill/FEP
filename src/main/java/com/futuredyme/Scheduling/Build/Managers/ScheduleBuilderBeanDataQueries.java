package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.JGraphT.Graphs.BandwidthClassificationGraph;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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

    @Override
    public @NotNull BandwidthClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getBandwidthGraph() {
        return scheduleBuilderBean.getSuitabilityBandwidthGraph();
    }

    @Override
    public Map<WorkTaskType, Integer> getWorkTaskTypeVolumeMap() {
        return scheduleBuilderBean.getSchedulingCache().getWorkProjectSeriesSet()
                .stream()
                .map(WorkProjectSeries::getWorkProjectSeriesSchema)
                .map(WorkProjectSeriesSchema::getDeliveryAllocations)
                .flatMap(List::stream)
                .collect(Collectors.groupingBy(DeliveryAllocation::getWorkTaskType))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(DeliveryAllocation::getVolume)
                                .reduce(Integer::sum)
                                .orElse(0)
                ));
    }

    @Override
    public Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> getClassificationSet() {
        return scheduleBuilderBean.getSchedulingCache().getAllClassifications();
    }
}
