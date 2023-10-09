package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;

import java.util.Set;

public interface FixedCycles {
    Set<LessonCycle> getFixedCycles(AcademicLevel academicLevel);
}
