package com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectConcurrencySnapshot;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Development.Annotations.SchedulingLogic;

public class SubjectConcurrencyLimitFunction extends AllocationCostFunction{
    private final SubjectConcurrencySnapshot concurrencySnapshot;
    private final ServiceProductCategory serviceProductCategory;
    private final int limit;
    private final int bandwidth;

    public SubjectConcurrencyLimitFunction(SubjectConcurrencySnapshot concurrencySnapshot, ServiceProductCategory serviceProductCategory, int limit, int bandwidth) {
        this.concurrencySnapshot = concurrencySnapshot;
        this.serviceProductCategory = serviceProductCategory;
        this.limit = limit;
        this.bandwidth = bandwidth;
    }

    @SchedulingLogic.SchedulingConstraint("Hard: limits total concurrency per AcademicSubject per CycleSubSpan.")
    @Override
    public Double apply(CombinedCycleSubSpan combinedCycleSubSpan) {
        int existingConcurrency = concurrencySnapshot.getPeakConcurrencyAcrossThisCombinedCycleSubSpan(serviceProductCategory, combinedCycleSubSpan);
        return existingConcurrency + bandwidth > limit ? Double.POSITIVE_INFINITY : existingConcurrency;
    }
}
