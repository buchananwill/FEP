package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkTaskTypeConcurrencySnapshot;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BandwidthGraphConcurrencyCostFunction extends AllocationCostFunction {

    private final WorkProjectSeriesFactory workProjectSeriesFactory;
    private final WorkTaskTypeConcurrencySnapshot snapshot;
    private final TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest;
    private final LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, List<Integer>> concurrencyDeltaAndLimitMap = new LinkedHashMap<>();

    public BandwidthGraphConcurrencyCostFunction(WorkProjectSeriesFactory workProjectSeriesFactory, WorkTaskTypeConcurrencySnapshot snapshot, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        this.workProjectSeriesFactory = workProjectSeriesFactory;
        this.snapshot = snapshot;
        this.taskRequest = taskRequest;
        prepareLayeredTraversal();
    }

    private void prepareLayeredTraversal() {
        WorkTaskTypeClassificationGraph bandwidthClassificationGraph = snapshot.getBandwidthClassificationGraph();
        LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> orderedConnectedComponent = bandwidthClassificationGraph.getBreadthFirstConnectedComponent(workProjectSeriesFactory.getWorkTaskType(taskRequest));
        Map<WorkTaskType, Integer> workTaskTypeBandwidthMap = workProjectSeriesFactory.getWorkTaskTypeBandwidthMap(taskRequest);
        int currentDelta = 0;
        int currentLimit = 0;
        for (Map.Entry<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> setSetEntry : orderedConnectedComponent.entrySet()) {
            Set<WorkTaskTypeBandwidthClassification> key = setSetEntry.getKey();
            Set<ProviderRoleSuitabilityClassification> value = setSetEntry.getValue();
            for (WorkTaskTypeBandwidthClassification classification : key) {
                Set<WorkTaskType> setOfT = classification.getSetOfT();
                for (WorkTaskType workTaskType : setOfT) {
                    Integer orDefault = workTaskTypeBandwidthMap.getOrDefault(workTaskType, 0);
                    currentDelta += orDefault;
                }
            }
            for (ProviderRoleSuitabilityClassification providerRoleSuitabilityClassification : value) {
                Set<Party> setOfT = providerRoleSuitabilityClassification.getSetOfT();
                currentLimit += setOfT.size();
            }
            concurrencyDeltaAndLimitMap.put(key, List.of(currentDelta, currentLimit));
        }
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubspanGroup) {
        return snapshot.compareComponentTraversal(concurrencyDeltaAndLimitMap, cycleSubspanGroup);
    }
}
