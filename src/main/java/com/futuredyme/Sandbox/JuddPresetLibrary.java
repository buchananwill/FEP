package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.LessonCycle;
import com.futuredyme.Data.EducationScheduling.LevelCycleBox;
import com.futuredyme.Data.EducationScheduling.PeriodCapacity;
import com.futuredyme.Data.Registry.LessonCycles;
import com.futuredyme.Data.Scheduling.Timetable;

import java.util.HashSet;
import java.util.Set;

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
