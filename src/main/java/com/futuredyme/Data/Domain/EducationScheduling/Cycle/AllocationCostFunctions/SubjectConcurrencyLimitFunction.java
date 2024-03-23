package com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.SubjectConcurrencySnapshot;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Development.Annotations.SchedulingLogic;

import java.util.HashMap;
import java.util.Map;

/**
 * TODO Replace this with a WorkTaskTypeConcurrencyLimit Function
 * */
public class SubjectConcurrencyLimitFunction extends AllocationCostFunction{
    private final SubjectConcurrencySnapshot concurrencySnapshot;
    private final KnowledgeDomain knowledgeDomain;
    private final int limit;
    private final int bandwidth;

    private final Map<CycleSubspanGroup, Double> currentCostCache = new HashMap<>();

    public SubjectConcurrencyLimitFunction(SubjectConcurrencySnapshot concurrencySnapshot, KnowledgeDomain knowledgeDomain, int limit, int bandwidth) {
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
