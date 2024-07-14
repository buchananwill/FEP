package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.BandwidthClassificationGraph;
import com.futuredyme.JGraphT.Graphs.WorkTaskTypeToPartyClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BandwidthGraphConcurrencyCostFunction extends AllocationCostFunction {

    private final WorkProjectSeriesFactory workProjectSeriesFactory;
    private final WorkTaskTypeConcurrencySnapshot snapshot;
    private final TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest;
    private LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>> concurrencyDeltaAndLimitMap;

    public BandwidthGraphConcurrencyCostFunction(WorkProjectSeriesFactory workProjectSeriesFactory, WorkTaskTypeConcurrencySnapshot snapshot, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        this.workProjectSeriesFactory = workProjectSeriesFactory;
        this.snapshot = snapshot;
        this.taskRequest = taskRequest;
        prepareLayeredTraversal();
    }

    private void prepareLayeredTraversal() {
        BandwidthClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> bandwidthClassificationGraph = snapshot.getBandwidthClassificationGraph();
        WorkTaskType workTaskTypeThisRequest = workProjectSeriesFactory.getWorkTaskType(taskRequest);
        Map<WorkTaskType, Integer> workTaskTypeBandwidthMap = workProjectSeriesFactory.getTaskRequestToWorkTaskTypeBandwidthMap(taskRequest);

        concurrencyDeltaAndLimitMap = bandwidthClassificationGraph.computeConcurrencyDeltaAndLimitMap(workTaskTypeThisRequest, workTaskTypeBandwidthMap);
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubspanGroup) {
        return snapshot.compareComponentTraversal(concurrencyDeltaAndLimitMap, cycleSubspanGroup);
    }
}
