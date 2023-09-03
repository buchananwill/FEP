package com.futuredyme.Development;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.SchoolBuilder;
import com.futuredyme.Data.EducationScheduling.School.SchoolFactory;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;

import java.util.ArrayList;
import java.util.List;

import static com.futuredyme.Sandbox.Utils.generateStudents;

public class UnitTest {
    public static void main(String[] args) {
        UISetup.initLAF();

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

        // Test Year groups.
        YearGroup year7Group = YearGroup.YEAR_7;

        // Loop length control.
        int numberOfStudentsPerYear = 180;
        List<Student> year7Students = generateStudents(numberOfStudentsPerYear, randomNameGenerator, year7Group);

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
        factory.buildYearGroup(year7Students, year7Group, new ArrayList<>());

    }
}
