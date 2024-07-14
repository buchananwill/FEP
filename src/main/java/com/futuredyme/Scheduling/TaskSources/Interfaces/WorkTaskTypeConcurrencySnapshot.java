package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.BandwidthClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

public interface WorkTaskTypeConcurrencySnapshot {

    Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup);

    Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> getAllClassifications();

    BandwidthClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getBandwidthClassificationGraph();

    Double compareComponentTraversal(LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>> concurrencyDeltaAndLimitMap, CycleSubspanGroup cycleSubspanGroup);
}
