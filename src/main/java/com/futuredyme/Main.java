package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.School.SchoolBuilder;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.SchoolFactory;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.Frames.GUITest;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;

import java.util.*;

public class Main {

    /** General Notes On Current Allocation Workflow:
     * 1. Creation of timetable framework.
     * 2. Manual designation of fixed cycles (e.g. Games)
     * 3. Allocation of AcademicSubjects or Courses designated as part of an intersecting box.
     * 4. Allocation of remaining courses.
     * */

    public static void main(String[] args) {
        UISetup.initLAF();

        // Loop length control.
        int numberOfAllocations = 4;

        // Intersection test subjects.
        List<SubjectName> intersectingSubjects = List.of(SubjectName.DESIGN_AND_T, SubjectName.MATHS);

        // Test Year groups.
        YearGroup year8Group = YearGroup.YEAR_8;
        YearGroup year7Group = YearGroup.YEAR_7;

        // Generalised LessonCycle Registry.
        LessonCycleRegistry cycleRegistry = new LessonCycleRegistry();
        CycleBoxRegistry cycleBoxRegistry = new CycleBoxRegistry();

        // Judd Sandbox Data.
        Timetable juddTimetableConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddTimetableConstants, cycleRegistry);
        SchoolBuilder juddBuilder = new SchoolBuilder(juddTimetableConstants, cycleRegistry, juddCourses, juddFixedCycles);

//        Benchmark.phaseBenchMarks(juddTimetableConstants);


        // Generalised Workflow instantiation.

        SchoolFactory factory = new SchoolFactory(juddBuilder, cycleBoxRegistry);

        // Injected test arguments.
        factory.buildYearGroup(numberOfAllocations, year8Group);
        factory.buildYearGroup(numberOfAllocations, year7Group);
        factory.buildYearGroup(numberOfAllocations, year8Group);
        factory.buildYearGroup(numberOfAllocations, year7Group);

        List<TessellationBox<TimetablePeriod>> allBoxes = factory.getAllBoxes();

        GUITest GUITestFrame = new GUITest(juddTimetableConstants, allBoxes);


        Benchmark.bencharkAllocatedCycleEfficiency(new TimetableQuery(juddTimetableConstants), cycleRegistry, cycleBoxRegistry);



        /** TODO:
         *  1. Create LessonCycleBox<Student> for each year group.
         *  2. Years 7 & 8 have no options.
         *  3. Years 9-11 have 4 options, plus obligatory courses.
         *  4. Years 12-13 have 4 options, plus 2 obligatory courses in Year 12 and 1 in year 13.
         *
         **/






    }

}