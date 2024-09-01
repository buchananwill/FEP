package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.Cache.ClassificationComponentTraversalMap;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

public interface WorkTaskTypeConcurrencySnapshot<T extends LongIdentifiable> {

    Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup);

    ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getBandwidthClassificationGraph();

    Double compareComponentTraversal(ClassificationComponentTraversalMap<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> concurrencyDeltaAndLimitMap, CycleSubspanGroup cycleSubspanGroup);

    Comparator<Classification<WorkTaskType,T, Set<WorkTaskTypeResourceRequirement>>> getWorkTaskTypeClassificationComparator();

    List<CycleSubspanGroup> getAllAllocatedCycleSubspanGroups(WorkTaskType workTaskType);
}
