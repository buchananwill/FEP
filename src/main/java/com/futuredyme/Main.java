package com.futuredyme;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxBuilder;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.School.SchoolBuilder;
import com.futuredyme.Data.EducationScheduling.School.SchoolBuilderCaterpillar;
import com.futuredyme.Data.EducationScheduling.School.SchoolBuilderInterface;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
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

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();


        // Test Year groups.
        YearGroup year7Group = YearGroup.YEAR_7;
        YearGroup year8Group = YearGroup.YEAR_8;
        YearGroup year9Group = YearGroup.YEAR_9;
        YearGroup year10Group = YearGroup.YEAR_10;
        YearGroup year11Group = YearGroup.YEAR_11;

        // Loop length control.
        int numberOfStudentsPerYear = 180;
        List<Student> year7Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year7Group);
        List<Student> year8Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year8Group);
        List<Student> year9Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year9Group);
        List<Student> year10Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year10Group);
        List<Student> year11Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year11Group);



        // Generalised LessonCycle Registry.
        LessonCycleRegistry cycleRegistry = new LessonCycleRegistry();
        CycleBoxRegistry cycleBoxRegistry = new CycleBoxRegistry();

        // Judd Sandbox Data.
        Timetable juddTimetableConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddTimetableConstants, cycleRegistry);
        TimetableQuery timetableQuery = new TimetableQuery(juddTimetableConstants);




        // Random Year 9 Subject choices.
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);

        List<Set<Course>> year9Electives = Utils.randomiseElectives(year9Students, randomElectiveSubjects, year9Group, 5);
        List<Set<Course>> year10Electives = Utils.randomiseElectives(year10Students, randomElectiveSubjects, year10Group, 4);
        List<Set<Course>> year11Electives = Utils.randomiseElectives(year11Students, randomElectiveSubjects, year11Group, 4);


        // Generalised Workflow instantiation.
        CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxRegistry);
        CycleFactoryBuilder juddCycleBuilder = new CycleFactoryBuilder(juddTimetableConstants, cycleRegistry, juddCourses, juddFixedCycles, cycleBoxRegistry);

        SchoolBuilderInterface builder = new SchoolBuilderCaterpillar(juddBoxBuilder, juddCycleBuilder);

        // Injected test arguments.
        builder.buildYearGroup(year11Students, year11Group, year11Electives, 30);
        builder.buildYearGroup(year10Students, year10Group, year10Electives, 30);
        builder.buildYearGroup(year9Students, year9Group, year9Electives, 30);
        builder.buildYearGroup(year8Students, year8Group, new ArrayList<>(), 30);
        builder.buildYearGroup(year7Students, year7Group, new ArrayList<>(), 30);

//        List<TessellationBox<TimetablePeriod>> allBoxes = factory.getAllBoxes();

        List<TessellationBox<Worker<CycleFactory>>> allBoxes = builder.getPersonBoxesMap()
                .values()
                .stream()
                .map(box -> (TessellationBox<Worker<CycleFactory>>) box)
                .toList();

        GUITest GUITestFrame = new GUITest(juddTimetableConstants, allBoxes);


//        Benchmark.bencharkAllocatedCycleEfficiency(new TimetableQuery(juddTimetableConstants), cycleRegistry, cycleBoxRegistry);





    }

}