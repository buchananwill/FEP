package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.Boxes.IntersectedCycleBoxSet;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;

import com.futuredyme.Data.EducationScheduling.School.SchoolBuilder;
import com.futuredyme.Data.EducationScheduling.School.SchoolFactory;
import com.futuredyme.Data.HungarianAuction.TaskOffering;
import com.futuredyme.Data.HungarianAuction.TaskExtractor;
import com.futuredyme.Data.HungarianAuction.TaskPool;
import com.futuredyme.Data.HungarianAuction.TaskSource;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycles;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.Frames.GUITest;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;

import java.util.*;
import java.util.stream.Collectors;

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
        int numberOfAllocations = 20;

        // Intersection test subject.
        SubjectName anIntersectingSubject = SubjectName.DESIGN_AND_T;

        // Test Year group.
        YearGroup testYearGroup = YearGroup.YEAR_8;

        // Generalised LessonCycle Registry.
        LessonCycles cycleRegistry = new LessonCycles();

        // Judd Sandbox Data.
        Timetable juddTimetableConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddTimetableConstants, cycleRegistry);
        SchoolBuilder juddBuilder = new SchoolBuilder(juddTimetableConstants, cycleRegistry, juddCourses, juddFixedCycles);

        // Generalised Workflow instantiation.

        SchoolFactory factory = new SchoolFactory(juddBuilder);

        // Injected test arguments.
        factory.buildSchool(numberOfAllocations, testYearGroup, anIntersectingSubject);

        List<TessellationBox<TimetablePeriod>> allBoxes = factory.getAllBoxes();

        GUITest GUITestFrame = new GUITest(juddTimetableConstants, allBoxes);


        Benchmark.bencharkAllocatedCycleEfficiency(new TimetableQuery(juddTimetableConstants), cycleRegistry);



        /** TODO:
         *  1. Create LessonCycleBox<Student> for each year group.
         *  2. Years 7 & 8 have no options.
         *  3. Years 9-11 have 4 options, plus obligatory courses.
         *  4. Years 12-13 have 4 options, plus 2 obligatory courses in Year 12 and 1 in year 13.
         *
         **/






    }

}