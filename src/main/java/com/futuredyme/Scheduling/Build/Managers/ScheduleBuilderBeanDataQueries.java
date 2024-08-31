package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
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
    public @NotNull ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getPartyBandwidthGraph() {
        return scheduleBuilderBean.getPartySuitabilityBandwidthGraph();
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
    public Set<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> getPartyBasedClassificationSet() {
        return scheduleBuilderBean.getSchedulingCache().getAllPartyClassifications(); //TODO change this for going via the party snapshot?
    }

    @Override
    public @NotNull ClassificationGraph<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getAssetBandwidthGraph() {
        return scheduleBuilderBean.getSchedulingCache().getAssetSnapshot().getBandwidthClassificationGraph();
    }

    @Override
    public Set<Classification<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>>> getAssetBasedClassificationSet() {
        return scheduleBuilderBean.getSchedulingCache().getAssetSnapshot().getBandwidthClassificationGraph().getAllTypeAReferences();
    }
}
