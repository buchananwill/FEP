package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getMaxConcurrency(AcademicSubject subject, CombinedCycleSubSpan combinedCycleSubSpan);

    int getConcurrency(AcademicSubject subject, CycleSubSpan cycleSubSpan);

    Set<LessonCycle> getCycleOverlaps(AcademicSubject subject, CombinedCycleSubSpan combinedCycleSubSpan);

    List<AcademicSubject> getAllSubjects();
}
