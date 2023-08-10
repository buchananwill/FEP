package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycles;
import com.futuredyme.Data.Scheduling.Timetable;

public class JuddPresetLibrary {

    Timetable juddTimetableConstants = JuddTimetableConstants.buildTimetable();
    private final JuddCoursePresets juddCourses = new JuddCoursePresets();
    private final LessonCycles cycleRegistry;
    private final JuddFixedCycles fixedCycles;

    public JuddPresetLibrary(LessonCycles cycleRegistry) {
        this.cycleRegistry = cycleRegistry;
        fixedCycles = new JuddFixedCycles(juddCourses, juddTimetableConstants, cycleRegistry);
    }




}
