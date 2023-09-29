package com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.SubjectConcurrency;
import com.futuredyme.Data.Scheduling.LessonTime;

public class SubjectConcurrencyLimitFunction extends AllocationCostFunction{
    private final SubjectConcurrency concurrencySnapshot;
    private final AcademicSubject academicSubject;
    private final int limit;
    private final int bandwidth;

    public SubjectConcurrencyLimitFunction(SubjectConcurrency concurrencySnapshot, AcademicSubject academicSubject, int limit, int bandwidth) {
        this.concurrencySnapshot = concurrencySnapshot;
        this.academicSubject = academicSubject;
        this.limit = limit;
        this.bandwidth = bandwidth;
    }

    @Override
    public Double apply(LessonTime lessonTime) {
        int existingConcurrency = concurrencySnapshot.getMaxConcurrency(academicSubject, lessonTime);
        return existingConcurrency + bandwidth > limit ? Double.POSITIVE_INFINITY : existingConcurrency;
    }
}
