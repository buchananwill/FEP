package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.Cache.ClassificationComponentTraversalMap;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public class AbsoluteConcurrencyCostFunction<T extends LongIdentifiable> extends AllocationCostFunction {

    private final WorkTaskTypeConcurrencySnapshot<T> snapshot;
    private final WorkTaskType workTaskTypeThisRequest;
    private final Map<WorkTaskType, Integer> workTaskTypeBandwidthMap;
    private ClassificationComponentTraversalMap<WorkTaskType, T, Set<ResourceRequirementItem>> concurrencyDeltaAndLimitMap;


    public AbsoluteConcurrencyCostFunction(WorkTaskTypeConcurrencySnapshot<T> snapshot, WorkTaskType workTaskTypeThisRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        this.snapshot = snapshot;
        this.workTaskTypeThisRequest = workTaskTypeThisRequest;
        this.workTaskTypeBandwidthMap = workTaskTypeBandwidthMap;
        prepareLayeredTraversal();
    }

    public static class Creator<T extends LongIdentifiable> implements CostFunctionCreator {

        private final Function<AllocationContext, WorkTaskTypeConcurrencySnapshot<T>> snapshotFunction;

        public Creator(Function<AllocationContext, WorkTaskTypeConcurrencySnapshot<T>> snapshotFunction) {

            this.snapshotFunction = snapshotFunction;
        }

        @Override
        public CycleSubspanGroupCostFunction createWith(AllocationContext allocationContext, WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            return new AbsoluteConcurrencyCostFunction<>(snapshotFunction.apply(allocationContext), workProjectSeriesFactory.getWorkTaskType(taskRequest), workProjectSeriesFactory.getTaskRequestToWorkTaskTypeBandwidthMap(taskRequest));
        }
    }

    private void prepareLayeredTraversal() {
        ClassificationGraph<WorkTaskType, T, Set<ResourceRequirementItem>, DefaultWeightedEdge> classificationGraph = snapshot.getBandwidthClassificationGraph();

        concurrencyDeltaAndLimitMap = classificationGraph.computeConcurrencyDeltaAndLimitMap(workTaskTypeThisRequest, workTaskTypeBandwidthMap, snapshot.getWorkTaskTypeClassificationComparator());
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubspanGroup) {
        return snapshot.compareComponentTraversal(concurrencyDeltaAndLimitMap, cycleSubspanGroup);
    }
}
