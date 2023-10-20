package com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductBasis;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectConcurrencySnapshot;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Development.Annotations.SchedulingLogic;

public class SubjectConcurrencyLimitFunction extends AllocationCostFunction{
    private final SubjectConcurrencySnapshot concurrencySnapshot;
    private final ServiceProductBasis serviceProductBasis;
    private final int limit;
    private final int bandwidth;

    public SubjectConcurrencyLimitFunction(SubjectConcurrencySnapshot concurrencySnapshot, ServiceProductBasis serviceProductBasis, int limit, int bandwidth) {
        this.concurrencySnapshot = concurrencySnapshot;
        this.serviceProductBasis = serviceProductBasis;
        this.limit = limit;
        this.bandwidth = bandwidth;
    }

    @SchedulingLogic.SchedulingConstraint("Hard: limits total concurrency per AcademicSubject per CycleSubSpan.")
    @Override
    public Double apply(CombinedCycleSubSpan combinedCycleSubSpan) {
        int existingConcurrency = concurrencySnapshot.getMaxConcurrency(serviceProductBasis, combinedCycleSubSpan);
        return existingConcurrency + bandwidth > limit ? Double.POSITIVE_INFINITY : existingConcurrency;
    }
}
