package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.CycleDivision;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getMaxConcurrency(AcademicSubject subject, LessonTime lessonTime);

    int getConcurrency(AcademicSubject subject, CycleDivision cycleDivision);

    Set<LessonCycle> getCycleOverlaps(AcademicSubject subject, LessonTime lessonTime);

    List<AcademicSubject> getAllSubjects();
}
