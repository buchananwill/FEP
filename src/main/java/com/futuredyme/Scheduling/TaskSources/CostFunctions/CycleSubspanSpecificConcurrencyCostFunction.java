package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.Cache.ClassificationComponentTraversalMap;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;

public abstract class CycleSubspanSpecificConcurrencyCostFunction<T extends LongIdentifiable> extends AllocationCostFunction {

    private final WorkTaskTypeConcurrencySnapshot<T> snapshot;
    private final WorkTaskType workTaskTypeThisRequest;
    private final Map<WorkTaskType, Integer> workTaskTypeBandwidthMap;

    public CycleSubspanSpecificConcurrencyCostFunction(WorkTaskTypeConcurrencySnapshot<T> snapshot, WorkTaskType workTaskTypeThisRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        this.snapshot = snapshot;
        this.workTaskTypeThisRequest = workTaskTypeThisRequest;
        this.workTaskTypeBandwidthMap = workTaskTypeBandwidthMap;
    }

    protected WorkTaskType getWorkTaskTypeThisRequest() {
        return workTaskTypeThisRequest;
    }

    protected WorkTaskTypeConcurrencySnapshot<T> getSnapshot() {
        return snapshot;
    }

    protected Map<WorkTaskType, Integer> getWorkTaskTypeBandwidthMap() {
        return workTaskTypeBandwidthMap;
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubspanGroup) {
        BiPredicate<Set<WorkTaskType>, Set<T>> inspectionPredicate = getInspectionPredicate(cycleSubspanGroup);
        LinkedHashMap<Classification<WorkTaskType, T, Set<ResourceRequirementItem>>, Boolean> classificationBooleanLinkedHashMap = snapshot.getBandwidthClassificationGraph().computeTraversalWithPredicate(workTaskTypeThisRequest, snapshot.getWorkTaskTypeClassificationComparator(), inspectionPredicate);
        if (classificationBooleanLinkedHashMap.containsValue(Boolean.FALSE)) return Double.POSITIVE_INFINITY;
        else return 0D;
    }

    protected abstract BiPredicate<Set<WorkTaskType>, Set<T>> getInspectionPredicate(CycleSubspanGroup cycleSubspanGroup);
}
