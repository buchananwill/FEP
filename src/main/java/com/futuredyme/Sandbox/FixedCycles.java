package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.LessonCycle;

import java.util.Set;

public interface FixedCycles {
    Set<LessonCycle> getFixedCycles(YearGroup yearGroup);
}
