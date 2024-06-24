package com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Scheduling.Build.Jank.WorkTaskTypeGraphComponent;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkTaskTypeConcurrencySnapshot;

import java.util.HashMap;
import java.util.Map;

/**
 * TODO Implement this properly using the {@link WorkTaskTypeGraphComponent }
 * */
public class WorkTaskTypeConcurrencyLimitFunction extends AllocationCostFunction{
    private final WorkTaskTypeConcurrencySnapshot concurrencySnapshot;
    private final WorkTaskType workTaskType;
    private final int limit;
    private final int bandwidth;

    private final Map<CycleSubspanGroup, Double> currentCostCache = new HashMap<>();

    public WorkTaskTypeConcurrencyLimitFunction(WorkTaskTypeConcurrencySnapshot concurrencySnapshot, WorkTaskType workTaskType, int limit, int bandwidth) {
        this.concurrencySnapshot = concurrencySnapshot;
        this.workTaskType = workTaskType;
        this.limit = limit;
        this.bandwidth = bandwidth;
    }

    @SchedulingLogic.SchedulingConstraint("Hard: limits total concurrency per AcademicSubject per CycleSubSpan.")
    @Override
    public Double apply(CycleSubspanGroup cycleSubSpanGroup) {
        return currentCostCache.computeIfAbsent(cycleSubSpanGroup, this::costComputation);
    }

    private double costComputation(CycleSubspanGroup cycleSubSpanGroup) {
        int existingConcurrency = concurrencySnapshot.getPeakConcurrencyAcrossCycleSubspanGroup(workTaskType, cycleSubSpanGroup);
        return existingConcurrency + bandwidth > limit ? Double.POSITIVE_INFINITY : limit - existingConcurrency;
    }
}
