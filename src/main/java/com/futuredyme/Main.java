package com.futuredyme;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxBuilder;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.Builders.PreComputedQueueSchoolBuilder;
import com.futuredyme.Data.EducationScheduling.School.Builders.GroundworksByAcademicLevelOnly;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
import com.futuredyme.Data.EducationScheduling.School.ResourceMetrics;
import com.futuredyme.Data.EducationScheduling.School.TaskQueueBuilder;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.Specific.Groups.YearGroup;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Generic.Party.Type.PersonRegistry;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.Frames.GUITest;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.Party.TestPersistence.persistEntitySource;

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
        JuddYearGroup year7Group = JuddYearGroup.YEAR_7;
        JuddYearGroup year8Group = JuddYearGroup.YEAR_8;
        JuddYearGroup year9Group = JuddYearGroup.YEAR_9;
        JuddYearGroup year10Group = JuddYearGroup.YEAR_10;
        JuddYearGroup year11Group = JuddYearGroup.YEAR_11;
        JuddYearGroup year12Group = JuddYearGroup.YEAR_12;
        JuddYearGroup year13Group = JuddYearGroup.YEAR_13;

        List<JuddYearGroup> allJuddYearGroups = List.of(year7Group,
                year8Group,
                year9Group,
                year10Group,
                year11Group,
                year12Group,
                year13Group);

        // Loop length control.
        int numberOfPersonsPerYear = 180;

        int difficultAllocationCounter = 0;
        int easyAllocationCounter = 0;

        LocalTime startOverallResilienceBenchMark = LocalTime.now();

//        while (difficultAllocationCounter < DIFFICULT_ALLOCATION_COUNT_LIMIT && easyAllocationCounter < EASY_ALLOCATION_THRESHOLD) {
//        while (Duration.between(startOverallResilienceBenchMark, LocalTime.now()).getSeconds() < 2) {
        // Generalised LessonCycle Registry.

        LocalTime start = LocalTime.now();

        LessonCycleRegistry cycleRegistry = new LessonCycleRegistry();
        CycleBoxRegistry cycleBoxRegistry = new CycleBoxRegistry();
        PersonRegistry personRegistry = new PersonRegistry();

        // Judd Sandbox Data.
        Cycle juddCycleConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddCycleConstants, cycleRegistry);
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);

        List<AcademicLevel> academicLevelList = allJuddYearGroups.stream().map(juddCourses::getAcademicLevel).toList();


        // Random Year Subject choices.
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);


        // Random persons
        List<Person> year7Persons = Utils.generatePersonsWithAcademicLevel(numberOfPersonsPerYear, randomNameGenerator, year7Group, juddCourses);
        year7Persons.forEach(person -> personRegistry.addPerson(person, juddCourses.getAcademicLevel(JuddYearGroup.YEAR_7)));
        List<Person> year8Persons = Utils.generatePersonsWithAcademicLevel(numberOfPersonsPerYear, randomNameGenerator, year8Group, juddCourses);
        year8Persons.forEach(person -> personRegistry.addPerson(person, juddCourses.getAcademicLevel(JuddYearGroup.YEAR_8)));
        List<Person> year9Persons = Utils.generatePersonsWithAcademicLevel(numberOfPersonsPerYear, randomNameGenerator, year9Group, juddCourses);
        year9Persons.forEach(person -> personRegistry.addPerson(person, juddCourses.getAcademicLevel(JuddYearGroup.YEAR_9)));
        List<Person> year10Persons = Utils.generatePersonsWithAcademicLevel(numberOfPersonsPerYear, randomNameGenerator, year10Group, juddCourses);
        year10Persons.forEach(person -> personRegistry.addPerson(person, juddCourses.getAcademicLevel(JuddYearGroup.YEAR_10)));
        List<Person> year11Persons = Utils.generatePersonsWithAcademicLevel(numberOfPersonsPerYear, randomNameGenerator, year11Group, juddCourses);
        year11Persons.forEach(person -> personRegistry.addPerson(person, juddCourses.getAcademicLevel(JuddYearGroup.YEAR_11)));
        List<Person> year12Persons = Utils.generatePersonsWithAcademicLevel(numberOfPersonsPerYear, randomNameGenerator, year12Group, juddCourses);
        year12Persons.forEach(person -> personRegistry.addPerson(person, juddCourses.getAcademicLevel(JuddYearGroup.YEAR_12)));
        List<Person> year13Persons = Utils.generatePersonsWithAcademicLevel(numberOfPersonsPerYear, randomNameGenerator, year13Group, juddCourses);
        year13Persons.forEach(person -> personRegistry.addPerson(person, juddCourses.getAcademicLevel(JuddYearGroup.YEAR_13)));

        Map<Person, ElectiveRanking> personElectiveRankingMap = new HashMap<>();
        Map<Person, Set<Course>> year9Electives = Utils.randomiseElectives(year9Persons, randomElectiveSubjects, year9Group, 5, personElectiveRankingMap);
        Map<Person, Set<Course>> year10Electives = Utils.randomiseElectives(year10Persons, randomElectiveSubjects, year10Group, 4, personElectiveRankingMap);
        Map<Person, Set<Course>> year11Electives = Utils.randomiseElectives(year11Persons, randomElectiveSubjects, year11Group, 4, personElectiveRankingMap);
        Map<Person, Set<Course>> year12Electives = Utils.randomiseElectives(year12Persons, randomElectiveSubjects, year12Group, 4, personElectiveRankingMap);
        Map<Person, Set<Course>> year13Electives = Utils.randomiseElectives(year13Persons, randomElectiveSubjects, year13Group, 4, personElectiveRankingMap);
        personRegistry.setPersonElectiveRankingMap(personElectiveRankingMap);
        Map<Person, Set<Course>> allElectives = new HashMap<>();
        allElectives.putAll(year9Electives);
        allElectives.putAll(year10Electives);
        allElectives.putAll(year11Electives);
        allElectives.putAll(year12Electives);
        allElectives.putAll(year13Electives);

        // Generalised Workflow instantiation.
        CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxRegistry);
        juddBoxBuilder.setPersonRegistryReadOnly(personRegistry);
        CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(juddCycleConstants, cycleRegistry, juddCourses, juddFixedCycles, cycleBoxRegistry);

        Groundworks groundworks = new GroundworksByAcademicLevelOnly(juddBoxBuilder, juddCycleFactoryBuilder);

        groundworks.initializeAcademicLevel(year13Persons, juddCourses.getAcademicLevel(year13Group), year13Electives.values().stream().toList(), 20);
        groundworks.initializeAcademicLevel(year12Persons, juddCourses.getAcademicLevel(year12Group), year12Electives.values().stream().toList(), 20);
        groundworks.initializeAcademicLevel(year11Persons, juddCourses.getAcademicLevel(year11Group), year11Electives.values().stream().toList(), 30);
        groundworks.initializeAcademicLevel(year10Persons, juddCourses.getAcademicLevel(year10Group), year10Electives.values().stream().toList(), 30);
        groundworks.initializeAcademicLevel(year9Persons, juddCourses.getAcademicLevel(year9Group), year9Electives.values().stream().toList(), 30);
        groundworks.initializeAcademicLevel(year8Persons, juddCourses.getAcademicLevel(year8Group), new ArrayList<>(), 30);
        groundworks.initializeAcademicLevel(year7Persons, juddCourses.getAcademicLevel(year7Group), new ArrayList<>(), 30);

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

        System.out.println("\n\nGrand total of period requirements over the two-week cycle: " + grandTotal + "\n\n");

        PreComputedQueueSchoolBuilder preComputedQueueSchoolBuilder = new PreComputedQueueSchoolBuilder(cycleBoxRegistry, juddCycleFactoryBuilder.getCycleFactoryRegistry(), cycleRegistry, personRegistry, taskQueueBuilder);
        preComputedQueueSchoolBuilder.setPersonToElectivesMap(allElectives);

        AllocationAuction.AuctionState auctionState = preComputedQueueSchoolBuilder.processTaskBatchQueue();

        if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
            academicLevelList.forEach(preComputedQueueSchoolBuilder::buildCompletedCycles);
            personRegistry.getAllEntries().forEach(preComputedQueueSchoolBuilder::enrollPerson);
        }

        List<SingleLayerCycleBox> singleLayerCycleBoxList = cycleBoxRegistry.getPersonBoxesMap().values().stream().toList();

        GUITest GUITestFrame = new GUITest(juddCycleConstants, singleLayerCycleBoxList, cycleRegistry);

        LocalTime end = LocalTime.now();

        Duration between = Duration.between(start, end);

        System.out.println("Total time taken: " + between.toMillis() + "ms to achieve: " + auctionState);

        if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
            Benchmark.benchmarkFacultySizeEfficiency(new TimetableQuery(juddCycleConstants), cycleRegistry);
            Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);
        }

        SessionFactory sessionFactory = HibernateDatabaseAccess.getDropAndCreateSession();

        ArrayList<YearGroup> yearGroups = new ArrayList<>(personRegistry.getAcademicLevelYearGroupMap().values());

        ArrayList<ElectiveRanking> electiveRankings = new ArrayList<>(personElectiveRankingMap.values());

        sessionFactory.inTransaction(session -> {
            persistEntitySource(session, new ArrayList<>(cycleRegistry.getAllLessonCycles()));
            persistEntitySource(session, yearGroups);
            persistEntitySource(session, electiveRankings);
            session.flush();

        });



    }


}
