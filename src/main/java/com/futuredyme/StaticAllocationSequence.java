package com.futuredyme;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.School.Builders.GroundworksByYearGroupOnly;
import com.futuredyme.Data.EducationScheduling.School.Builders.SchoolBuilderTree;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
import com.futuredyme.Data.EducationScheduling.School.SchoolBuilderInterface;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Data.Scheduling.Models.Cycle;
import com.futuredyme.Data.Scheduling.Functions.TimetableQuery;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;

public class StaticAllocationSequence {

    private static final int DIFFICULT_ALLOCATION_COUNT_LIMIT = 10;
    private static final int EASY_ALLOCATION_THRESHOLD = 50;

    /**
     * General Notes On Current Allocation Workflow:
     * 1. Creation of timetable framework.
     * 2. Manual designation of fixed cycles (e.g. Games)
     * 3. Allocation of AcademicSubjects or Courses designated as part of an intersecting box.
     * 4. Allocation of remaining courses.
     */

    public static void main(String[] args) {

        UISetup.initLAF();

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();



        // Test Year groups.
        YearGroup year7Group = YearGroup.YEAR_7;
        YearGroup year8Group = YearGroup.YEAR_8;
        YearGroup year9Group = YearGroup.YEAR_9;
        YearGroup year10Group = YearGroup.YEAR_10;
        YearGroup year11Group = YearGroup.YEAR_11;
        YearGroup year12Group = YearGroup.YEAR_12;
        YearGroup year13Group = YearGroup.YEAR_13;

        // Loop length control.
        int numberOfStudentsPerYear = 180;

        int difficultAllocationCounter = 0;
        int easyAllocationCounter = 0;

        LocalTime startOverallResilienceBenchMark = LocalTime.now();

        while (difficultAllocationCounter < DIFFICULT_ALLOCATION_COUNT_LIMIT && easyAllocationCounter < EASY_ALLOCATION_THRESHOLD) {
//        while (Duration.between(startOverallResilienceBenchMark, LocalTime.now()).getSeconds() < 2) {
        LocalTime start = LocalTime.now();
        // Generalised LessonCycle Registry.
        LessonCycleRegistry cycleRegistry = new LessonCycleRegistry();
        CycleBoxRegistry cycleBoxRegistry = new CycleBoxRegistry();

        // Judd Sandbox Data.
        Cycle juddCycleConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddCycleConstants, cycleRegistry);
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);


        // Random Year 9 Subject choices.
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);


            // Randomise students
            List<Student> year7Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year7Group);
            List<Student> year8Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year8Group);
            List<Student> year9Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year9Group);
            List<Student> year10Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year10Group);
            List<Student> year11Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year11Group);
            List<Student> year12Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year12Group);
            List<Student> year13Students = Utils.generateStudents(numberOfStudentsPerYear, randomNameGenerator, year13Group);


            List<Set<Course>> year9Electives = Utils.randomiseElectives(year9Students, randomElectiveSubjects, year9Group, 5);
            List<Set<Course>> year10Electives = Utils.randomiseElectives(year10Students, randomElectiveSubjects, year10Group, 4);
            List<Set<Course>> year11Electives = Utils.randomiseElectives(year11Students, randomElectiveSubjects, year11Group, 4);
            List<Set<Course>> year12Electives = Utils.randomiseElectives(year12Students, randomElectiveSubjects, year12Group, 4);
            List<Set<Course>> year13Electives = Utils.randomiseElectives(year13Students, randomElectiveSubjects, year13Group, 4);


            // Generalised Workflow instantiation.
            CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxRegistry);
            CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(juddCycleConstants, cycleRegistry, juddCourses, juddFixedCycles, cycleBoxRegistry);

            Groundworks groundworks = new GroundworksByYearGroupOnly(juddBoxBuilder, juddCycleFactoryBuilder);
            SchoolBuilderInterface builder = new SchoolBuilderTree(cycleBoxRegistry, juddCycleFactoryBuilder.getCycleFactoryRegistry(), cycleRegistry);


            groundworks.initializeYearGroup(year13Students, year13Group, year13Electives, 20);
            groundworks.initializeYearGroup(year12Students, year12Group, year12Electives, 20);
            groundworks.initializeYearGroup(year11Students, year11Group, year11Electives, 30);
            groundworks.initializeYearGroup(year10Students, year10Group, year10Electives, 30);
            groundworks.initializeYearGroup(year9Students, year9Group, year9Electives, 30);
            groundworks.initializeYearGroup(year8Students, year8Group, new ArrayList<>(), 30);
            groundworks.initializeYearGroup(year7Students, year7Group, new ArrayList<>(), 30);


            // Test allocations.
            try {
                builder.allocateYearGroup(year13Students, year13Group);
                builder.allocateYearGroup(year12Students, year12Group);
                builder.allocateYearGroup(year11Students, year11Group);
                builder.allocateYearGroup(year10Students, year10Group);
                builder.allocateYearGroup(year9Students, year9Group);
                builder.allocateYearGroup(year8Students, year8Group);
                builder.allocateYearGroup(year7Students, year7Group);
            } catch (Exception e) {
                if (e.getMessage().equals("Long allocation.")) {
                    difficultAllocationCounter++;
                    continue;
                } else {
                    e.printStackTrace();
                    throw new RuntimeException();
                }
            }


            //noinspection unchecked CURRENTLY ONLY PROCESSING STUDENTS.
//            List<SingleLayerCycleBox<Student>> allBoxes = builder.getPersonBoxesMap()
//                    .values()
//                    .stream()
//                    .map(box -> (SingleLayerCycleBox<Student>) box)
//                    .toList();

//        GUITest GUITestFrame = new GUITest(juddTimetableConstants, allBoxes, cycleRegistry);

            LocalTime end = LocalTime.now();

            Duration between = Duration.between(start, end);

            System.out.println("Total time taken: " + between.toMillis() + "ms to allocate 1260 students.");

//            Benchmark.bencharkAllocatedCycleEfficiency(new TimetableQuery(juddTimetableConstants), cycleRegistry, cycleBoxRegistry);
            easyAllocationCounter++;
        }

        LocalTime endOverallResilienceBenchmark = LocalTime.now();

        String result = difficultAllocationCounter >= DIFFICULT_ALLOCATION_COUNT_LIMIT ? "Time to generate " + difficultAllocationCounter +  "long allocations: " : "Total running time for " + EASY_ALLOCATION_THRESHOLD + " easy allocations: ";


            System.out.println(result + Duration.between(startOverallResilienceBenchMark, endOverallResilienceBenchmark).getSeconds() + "s");


        double percentageHardAllocations = (double) difficultAllocationCounter / (easyAllocationCounter + difficultAllocationCounter) * 100;
        System.out.println("Long allocation rate: " + percentageHardAllocations + "%");

    }

}