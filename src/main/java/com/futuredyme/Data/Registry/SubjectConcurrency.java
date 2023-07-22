package com.futuredyme.Data.Registry;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.LessonCycle;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.util.Set;

public interface SubjectConcurrency {
    int getMaxConcurrency(AcademicSubject subject, LessonTime lessonTime);

    int getConcurrency(AcademicSubject subject, TimetablePeriod timetablePeriod);

    Set<LessonCycle> getExclusions(AcademicSubject subject, LessonTime lessonTime);
}
