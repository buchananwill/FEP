package com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

public interface WorkTaskTypeConcurrencySnapshot {

    Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup);

    Set<WorkTaskTypeBandwidthClassification> getAllClassifications();

    WorkTaskTypeClassificationGraph getBandwidthClassificationGraph();

    Double compareComponentTraversal(LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, List<Integer>> concurrencyDeltaAndLimitMap, CycleSubspanGroup cycleSubspanGroup);
}
