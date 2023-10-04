package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;

import java.util.Set;

public interface FixedCycles {
    Set<LessonCycle> getFixedCycles(AcademicLevel academicLevel);
}
