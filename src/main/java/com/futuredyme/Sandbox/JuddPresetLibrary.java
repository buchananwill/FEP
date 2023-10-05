package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.LessonCycleRegistry;
import com.futuredyme.Data.Scheduling.Models.Cycle;

public class JuddPresetLibrary {

    Cycle juddCycleConstants = JuddTimetableConstants.buildTimetable();
    private final JuddCoursePresets juddCourses = new JuddCoursePresets();
    private final LessonCycleRegistry cycleRegistry;
    private final JuddFixedCycles fixedCycles;

    public JuddPresetLibrary(LessonCycleRegistry cycleRegistry) {
        this.cycleRegistry = cycleRegistry;
        fixedCycles = new JuddFixedCycles(juddCourses, juddCycleConstants, cycleRegistry);
    }




}
