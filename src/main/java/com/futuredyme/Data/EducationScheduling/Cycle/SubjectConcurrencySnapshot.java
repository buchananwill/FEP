package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Scheduling.Models.CombinedCycleTimeSpan;
import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getMaxConcurrency(AcademicSubject subject, CombinedCycleTimeSpan combinedCycleTimeSpan);

    int getConcurrency(AcademicSubject subject, CycleTimeSpan cycleTimeSpan);

    Set<LessonCycle> getCycleOverlaps(AcademicSubject subject, CombinedCycleTimeSpan combinedCycleTimeSpan);

    List<AcademicSubject> getAllSubjects();
}
