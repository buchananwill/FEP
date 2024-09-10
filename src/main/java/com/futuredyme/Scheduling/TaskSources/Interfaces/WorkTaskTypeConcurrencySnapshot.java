package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.Cache.ClassificationComponentTraversalMap;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface WorkTaskTypeConcurrencySnapshot<T extends LongIdentifiable> {

    Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup);

    ClassificationGraph<WorkTaskType, T, Set<ResourceRequirementItem>, DefaultWeightedEdge> getBandwidthClassificationGraph();

    Double compareComponentTraversal(ClassificationComponentTraversalMap<WorkTaskType, T, Set<ResourceRequirementItem>> concurrencyDeltaAndLimitMap, CycleSubspanGroup cycleSubspanGroup);

    Comparator<Classification<WorkTaskType,T, Set<ResourceRequirementItem>>> getWorkTaskTypeClassificationComparator();

    List<CycleSubspanGroup> getAllAllocatedCycleSubspanGroups(WorkTaskType workTaskType);

    Map<CycleSubspan, Set<WorkProjectSeries>> getAllocationsAcross(CycleSubspanGroup cycleSubspanGroup, Set<WorkTaskType> setWorkTaskTypes);
}
