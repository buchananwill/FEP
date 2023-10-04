package com.futuredyme;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxBuilder;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.Builders.PreComputedQueueSchoolBuilder;
import com.futuredyme.Data.EducationScheduling.School.Builders.GroundworksByAcademicLevelOnly;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
import com.futuredyme.Data.EducationScheduling.School.ResourceMetrics;
import com.futuredyme.Data.EducationScheduling.School.TaskQueueBuilder;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Data.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Scheduling.Models.Cycle;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main {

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

        List<YearGroup> allYearGroups = List.of(year7Group,
                year8Group,
                year9Group,
                year10Group,
                year11Group,
                year12Group,
                year13Group);

        // Loop length control.
        int numberOfStudentsPerYear = 180;

        int difficultAllocationCounter = 0;
        int easyAllocationCounter = 0;

        LocalTime startOverallResilienceBenchMark = LocalTime.now();

//        while (difficultAllocationCounter < DIFFICULT_ALLOCATION_COUNT_LIMIT && easyAllocationCounter < EASY_ALLOCATION_THRESHOLD) {
//        while (Duration.between(startOverallResilienceBenchMark, LocalTime.now()).getSeconds() < 2) {
        // Generalised LessonCycle Registry.
        while (easyAllocationCounter < 1) {
        LocalTime start = LocalTime.now();

        LessonCycleRegistry cycleRegistry = new LessonCycleRegistry();
        CycleBoxRegistry cycleBoxRegistry = new CycleBoxRegistry();

        // Judd Sandbox Data.
        Cycle juddCycleConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddCycleConstants, cycleRegistry);
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);

            List<AcademicLevel> academicLevelList = allYearGroups.stream().map(juddCourses::getAcademicLevel).toList();


            // Random Year Subject choices.
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);


            // Randomise students
            List<Student> year7Students = Utils.generateStudentsWithAcademicLevel(numberOfStudentsPerYear, randomNameGenerator, year7Group, juddCourses);
            List<Student> year8Students = Utils.generateStudentsWithAcademicLevel(numberOfStudentsPerYear, randomNameGenerator, year8Group, juddCourses);
            List<Student> year9Students = Utils.generateStudentsWithAcademicLevel(numberOfStudentsPerYear, randomNameGenerator, year9Group, juddCourses);
            List<Student> year10Students = Utils.generateStudentsWithAcademicLevel(numberOfStudentsPerYear, randomNameGenerator, year10Group, juddCourses);
            List<Student> year11Students = Utils.generateStudentsWithAcademicLevel(numberOfStudentsPerYear, randomNameGenerator, year11Group, juddCourses);
            List<Student> year12Students = Utils.generateStudentsWithAcademicLevel(numberOfStudentsPerYear, randomNameGenerator, year12Group, juddCourses);
            List<Student> year13Students = Utils.generateStudentsWithAcademicLevel(numberOfStudentsPerYear, randomNameGenerator, year13Group, juddCourses);


            List<Set<Course>> year9Electives = Utils.randomiseElectives(year9Students, randomElectiveSubjects, year9Group, 5);
            List<Set<Course>> year10Electives = Utils.randomiseElectives(year10Students, randomElectiveSubjects, year10Group, 4);
            List<Set<Course>> year11Electives = Utils.randomiseElectives(year11Students, randomElectiveSubjects, year11Group, 4);
            List<Set<Course>> year12Electives = Utils.randomiseElectives(year12Students, randomElectiveSubjects, year12Group, 4);
            List<Set<Course>> year13Electives = Utils.randomiseElectives(year13Students, randomElectiveSubjects, year13Group, 4);


            // Generalised Workflow instantiation.
            CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxRegistry);
            CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(juddCycleConstants, cycleRegistry, juddCourses, juddFixedCycles, cycleBoxRegistry);

            Groundworks groundworks = new GroundworksByAcademicLevelOnly(juddBoxBuilder, juddCycleFactoryBuilder);

            groundworks.initializeAcademicLevel(year13Students, juddCourses.getAcademicLevel(year13Group), year13Electives, 20);
            groundworks.initializeAcademicLevel(year12Students, juddCourses.getAcademicLevel(year12Group), year12Electives, 20);
            groundworks.initializeAcademicLevel(year11Students, juddCourses.getAcademicLevel(year11Group), year11Electives, 30);
            groundworks.initializeAcademicLevel(year10Students, juddCourses.getAcademicLevel(year10Group), year10Electives, 30);
            groundworks.initializeAcademicLevel(year9Students, juddCourses.getAcademicLevel(year9Group), year9Electives, 30);
            groundworks.initializeAcademicLevel(year8Students, juddCourses.getAcademicLevel(year8Group), new ArrayList<>(), 30);
            groundworks.initializeAcademicLevel(year7Students, juddCourses.getAcademicLevel(year7Group), new ArrayList<>(), 30);

            TaskQueueBuilder taskQueueBuilder = new TaskQueueBuilder(cycleBoxRegistry, juddCycleFactoryBuilder.getCycleFactoryRegistry());

            academicLevelList.forEach(taskQueueBuilder::addAcademicLevel);

            Set<AcademicSubject> allSubjects = juddCourses.getAllSubjects();

            int grandTotal = 0;

            for (Map.Entry<AcademicSubject, Integer> entry : allSubjects.stream().collect(Collectors.toMap(
                    Function.identity(),
                    subject -> ResourceMetrics.countVenuePeriodRequirements(juddCycleFactoryBuilder.getCycleFactoryRegistry(), subject)
            )).entrySet()) {
                AcademicSubject key = entry.getKey();
                Integer value = entry.getValue();
                grandTotal += value;
                System.out.println(key.toString() + " -- " + value + " -- requirements for venue period consumption.");
            }

            System.out.println("\n\nGrand total of period requirements over the two-week cycle: " + grandTotal +"\n\n");

            PreComputedQueueSchoolBuilder preComputedQueueSchoolBuilder = new PreComputedQueueSchoolBuilder(cycleBoxRegistry, juddCycleFactoryBuilder.getCycleFactoryRegistry(), cycleRegistry, taskQueueBuilder);

            AllocationAuction.AuctionState auctionState = preComputedQueueSchoolBuilder.processTaskBatchQueue();

            if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
                academicLevelList.forEach(preComputedQueueSchoolBuilder::buildCompletedCycles);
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

            System.out.println("Total time taken: " + between.toMillis() + "ms to achieve: " + auctionState);

            if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
                Benchmark.benchmarkFacultySizeEfficiency(new TimetableQuery(juddCycleConstants), cycleRegistry);
                Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);
            }
        easyAllocationCounter++;
        }
//        }

//        LocalTime endOverallResilienceBenchmark = LocalTime.now();

//        String result = difficultAllocationCounter >= DIFFICULT_ALLOCATION_COUNT_LIMIT ? "Time to generate " + difficultAllocationCounter +  "long allocations: " : "Total running time for " + EASY_ALLOCATION_THRESHOLD + " easy allocations: ";


//            System.out.println(result + Duration.between(startOverallResilienceBenchMark, endOverallResilienceBenchmark).getSeconds() + "s");


//        double percentageHardAllocations = (double) difficultAllocationCounter / (easyAllocationCounter + difficultAllocationCounter) * 100;
//        System.out.println("Long allocation rate: " + percentageHardAllocations + "%");

    }

}