package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.JGraphT.Graphs.BandwidthClassificationGraph;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface BuildDataQueries {
    Set<WorkProjectSeries> getWorkProjectSeriesSet();
    List<NoOverlapDomainBox> getNoOverlapDomainBoxList();
    List<WorkSchemaNodeTaskSource> getTaskSourceList(NoOverlapDomainBox noOverlapDomainBox);

    FeasibilityReport getFeasibilityReport();

    @NotNull BandwidthClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getBandwidthGraph();

    Map<WorkTaskType, Integer> getWorkTaskTypeVolumeMap();

    Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> getClassificationSet();
}
