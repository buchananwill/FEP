package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Sandbox.YearGroup;

import java.util.Set;

public interface FixedCycles {
    Set<LessonCycle> getFixedCycles(YearGroup yearGroup);
}
