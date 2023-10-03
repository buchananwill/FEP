package com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.SubjectConcurrencySnapshot;
import com.futuredyme.Data.Scheduling.Models.CombinedCycleTimeSpan;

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
    public Double apply(CombinedCycleTimeSpan combinedCycleTimeSpan) {
        int existingConcurrency = concurrencySnapshot.getMaxConcurrency(academicSubject, combinedCycleTimeSpan);
        return existingConcurrency + bandwidth > limit ? Double.POSITIVE_INFINITY : existingConcurrency;
    }
}
