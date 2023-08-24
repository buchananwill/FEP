package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.School.SchoolBuilder;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.SchoolFactory;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.Frames.GUITest;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;

import java.util.*;
import java.util.stream.Stream;

public class Main {

    /** General Notes On Current Allocation Workflow:
     * 1. Creation of timetable framework.
     * 2. Manual designation of fixed cycles (e.g. Games)
     * 3. Allocation of AcademicSubjects or Courses designated as part of an intersecting box.
     * 4. Allocation of remaining courses.
     * */

    public static void main(String[] args) {
        UISetup.initLAF();

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();


        // Test Year groups.
        YearGroup year7Group = YearGroup.YEAR_7;
        YearGroup year8Group = YearGroup.YEAR_8;

        // Loop length control.
        int numberOfStudentsPerYear = 180;
        List<Student> year7Students = generateStudents(numberOfStudentsPerYear, randomNameGenerator, year7Group);
        List<Student> year8Students = generateStudents(numberOfStudentsPerYear, randomNameGenerator, year8Group);
        ArrayList<Student> allStudents = new ArrayList<>(year8Students);
        allStudents.addAll(year7Students);


        // Generalised LessonCycle Registry.
        LessonCycleRegistry cycleRegistry = new LessonCycleRegistry();
        CycleBoxRegistry cycleBoxRegistry = new CycleBoxRegistry();

        // Judd Sandbox Data.
        Timetable juddTimetableConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddTimetableConstants, cycleRegistry);

        // Generalised Workflow instantiation.
        SchoolBuilder juddBuilder = new SchoolBuilder(juddTimetableConstants, cycleRegistry, juddCourses, juddFixedCycles);
        SchoolFactory factory = new SchoolFactory(juddBuilder, cycleBoxRegistry);

        // Injected test arguments.
        factory.buildYearGroup(allStudents);

        List<TessellationBox<TimetablePeriod>> allBoxes = factory.getAllBoxes();

        GUITest GUITestFrame = new GUITest(juddTimetableConstants, allBoxes);


        Benchmark.bencharkAllocatedCycleEfficiency(new TimetableQuery(juddTimetableConstants), cycleRegistry, cycleBoxRegistry);



        /** TODO:
         *  1. Create LessonCycleBox<Student> for each year group. DONE
         *  2. Years 7 & 8 have no options. DONE
         *  3. Years 9-11 have 4 options, plus obligatory courses.
         *  4. Years 12-13 have 4 options, plus 2 obligatory courses in Year 12 and 1 in year 13.
         *
         **/






    }

    private static List<Student> generateStudents(int numberOfStudentsPerYear, RandomNameGenerator randomNameGenerator, YearGroup yearGroup) {
        return Stream.generate(randomNameGenerator::getNextName)
                .limit(numberOfStudentsPerYear)
                .map(fullName -> fullName.split(" "))
                .map(array -> new Student(array[0], array[1]))
                .map(student -> student.setCurrentYearGroup(yearGroup))
                .toList();
    }

}