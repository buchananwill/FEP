package com.futuredyme.DomainData.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.DomainData.EducationScheduling.Cycle.SubjectConcurrencySnapshot;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Development.Annotations.SchedulingLogic;

public class SubjectConcurrencyLimitFunction extends AllocationCostFunction{
    private final SubjectConcurrencySnapshot concurrencySnapshot;
    private final KnowledgeDomain knowledgeDomain;
    private final int limit;
    private final int bandwidth;

    public SubjectConcurrencyLimitFunction(SubjectConcurrencySnapshot concurrencySnapshot, KnowledgeDomain knowledgeDomain, int limit, int bandwidth) {
        this.concurrencySnapshot = concurrencySnapshot;
        this.knowledgeDomain = knowledgeDomain;
        this.limit = limit;
        this.bandwidth = bandwidth;
    }

    @SchedulingLogic.SchedulingConstraint("Hard: limits total concurrency per AcademicSubject per CycleSubSpan.")
    @Override
    public Double apply(CycleSubspanGroup cycleSubSpanGroup) {
        int existingConcurrency = concurrencySnapshot.getPeakConcurrencyAcrossThisCombinedCycleSubSpan(knowledgeDomain, cycleSubSpanGroup);
        return existingConcurrency + bandwidth > limit ? Double.POSITIVE_INFINITY : limit - existingConcurrency;
    }
}
