package com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions;

import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectConcurrencySnapshot;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;

public class SubjectConcurrencyLimitFunction extends AllocationCostFunction{
    private final SubjectConcurrencySnapshot concurrencySnapshot;
    private final AcademicSubject academicSubject;
    private final int limit;
    private final int bandwidth;

    public SubjectConcurrencyLimitFunction(SubjectConcurrencySnapshot concurrencySnapshot, AcademicSubject academicSubject, int limit, int bandwidth) {
        this.concurrencySnapshot = concurrencySnapshot;
        this.academicSubject = academicSubject;
        this.limit = limit;
        this.bandwidth = bandwidth;
    }

    @Override
    public Double apply(CombinedCycleSubSpan combinedCycleSubSpan) {
        int existingConcurrency = concurrencySnapshot.getMaxConcurrency(academicSubject, combinedCycleSubSpan);
        return existingConcurrency + bandwidth > limit ? Double.POSITIVE_INFINITY : existingConcurrency;
    }
}
