package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.Cache.ClassificationComponentTraversalMap;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BandwidthGraphConcurrencyCostFunction<T extends LongIdentifiable> extends AllocationCostFunction {

    private final WorkTaskTypeConcurrencySnapshot<T> snapshot;
    private final WorkTaskType workTaskTypeThisRequest;
    private final Map<WorkTaskType, Integer> workTaskTypeBandwidthMap;
    private ClassificationComponentTraversalMap<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> concurrencyDeltaAndLimitMap;


    public BandwidthGraphConcurrencyCostFunction(WorkTaskTypeConcurrencySnapshot<T> snapshot, WorkTaskType workTaskTypeThisRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        this.snapshot = snapshot;
        this.workTaskTypeThisRequest = workTaskTypeThisRequest;
        this.workTaskTypeBandwidthMap = workTaskTypeBandwidthMap;
        prepareLayeredTraversal();
    }

    private void prepareLayeredTraversal() {
        ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> classificationGraph = snapshot.getBandwidthClassificationGraph();

        concurrencyDeltaAndLimitMap = classificationGraph.computeConcurrencyDeltaAndLimitMap(workTaskTypeThisRequest, workTaskTypeBandwidthMap, snapshot.getWorkTaskTypeClassificationComparator());
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubspanGroup) {
        return snapshot.compareComponentTraversal(concurrencyDeltaAndLimitMap, cycleSubspanGroup);
    }
}
