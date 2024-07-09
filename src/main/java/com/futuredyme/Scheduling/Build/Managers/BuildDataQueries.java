package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface BuildDataQueries {
    Set<WorkProjectSeries> getWorkProjectSeriesSet();
    List<NoOverlapDomainBox> getNoOverlapDomainBoxList();
    List<WorkSchemaNodeTaskSource> getTaskSourceList(NoOverlapDomainBox noOverlapDomainBox);

    FeasibilityReport getFeasibilityReport();

    WorkTaskTypeClassificationGraph getBandwidthGraph();

    Map<WorkTaskType, Integer> getWorkTaskTypeVolumeMap();

    Set<WorkTaskTypeBandwidthClassification> getClassificationSet();
}
