package com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.AllocationCostFunctions;

import com.futuredyme.EducationScheduling.Build.Jank.WorkTaskTypeGraphComponent;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces.WorkConcurrencySnapshot;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Development.Annotations.SchedulingLogic;

import java.util.HashMap;
import java.util.Map;

/**
 * TODO Implement this properly using the {@link WorkTaskTypeGraphComponent }
 * */
public class WorkTaskTypeConcurrencyLimitFunction extends AllocationCostFunction{
    private final WorkConcurrencySnapshot concurrencySnapshot;
    private final KnowledgeDomain knowledgeDomain;
    private final int limit;
    private final int bandwidth;

    private final Map<CycleSubspanGroup, Double> currentCostCache = new HashMap<>();

    public WorkTaskTypeConcurrencyLimitFunction(WorkConcurrencySnapshot concurrencySnapshot, KnowledgeDomain knowledgeDomain, int limit, int bandwidth) {
        this.concurrencySnapshot = concurrencySnapshot;
        this.knowledgeDomain = knowledgeDomain;
        this.limit = limit;
        this.bandwidth = bandwidth;
    }

    @SchedulingLogic.SchedulingConstraint("Hard: limits total concurrency per AcademicSubject per CycleSubSpan.")
    @Override
    public Double apply(CycleSubspanGroup cycleSubSpanGroup) {
        return currentCostCache.computeIfAbsent(cycleSubSpanGroup, this::costComputation);
    }

    private double costComputation(CycleSubspanGroup cycleSubSpanGroup) {
        int existingConcurrency = concurrencySnapshot.getPeakConcurrencyAcrossCycleSubspanGroup(knowledgeDomain, cycleSubSpanGroup);
        return existingConcurrency + bandwidth > limit ? Double.POSITIVE_INFINITY : limit - existingConcurrency;
    }
}
