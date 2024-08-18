package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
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

    @NotNull
    ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getPartyBandwidthGraph();
    Set<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> getPartyBasedClassificationSet();
    @NotNull
    ClassificationGraph<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getAssetBandwidthGraph();
    Set<Classification<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>>> getAssetBasedClassificationSet();

    Map<WorkTaskType, Integer> getWorkTaskTypeVolumeMap();

}
