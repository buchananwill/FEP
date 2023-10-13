package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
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
import com.futuredyme.Data.Specific.Education.Elective;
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
import com.futuredyme.REST.AcademicScheduling.Services.ElectiveService;
import com.futuredyme.REST.AcademicScheduling.Services.StudentService;
import com.futuredyme.Sandbox.*;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.jetbrains.annotations.NotNull;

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

        /*

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();
        PersonRegistry personRegistry;
        AcademicLevel academicLevel7;
        AcademicLevel academicLevel8;
        AcademicLevel academicLevel9;
        AcademicLevel academicLevel10;
        AcademicLevel academicLevel11;
        AcademicLevel academicLevel12;
        AcademicLevel academicLevel13;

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


        personRegistry = new PersonRegistry();


        JuddCoursePresets juddCourses = new JuddCoursePresets();
        academicLevel7 = juddCourses.getAcademicLevel(year7Group);
        academicLevel8 = juddCourses.getAcademicLevel(year8Group);
        academicLevel9 = juddCourses.getAcademicLevel(year9Group);
        academicLevel10 = juddCourses.getAcademicLevel(year10Group);
        academicLevel11 = juddCourses.getAcademicLevel(year11Group);
        academicLevel12 = juddCourses.getAcademicLevel(year12Group);
        academicLevel13 = juddCourses.getAcademicLevel(year13Group);


        int numberOfPersonsPerYear = 180;
//
        List<AcademicLevel> academicLevelList = allJuddYearGroups.stream().map(juddCourses::getAcademicLevel).toList();
        
        // Random Year Subject choices.
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);


        // Random persons
        List<Person> year7Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
        year7Persons.forEach(person -> GenerateStudentBodyWithElectives.registerStudents(person, personRegistry, academicLevel7));

        List<Person> year8Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
        year8Persons.forEach(person -> GenerateStudentBodyWithElectives.registerStudents(person, personRegistry, academicLevel8));

        List<Person> year9Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
        year9Persons.forEach(person -> GenerateStudentBodyWithElectives.registerStudents(person, personRegistry, academicLevel9));

        List<Person> year10Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
        year10Persons.forEach(person -> GenerateStudentBodyWithElectives.registerStudents(person, personRegistry, academicLevel10));

        List<Person> year11Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
        year11Persons.forEach(person -> GenerateStudentBodyWithElectives.registerStudents(person, personRegistry, academicLevel11));

        List<Person> year12Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
        year12Persons.forEach(person -> GenerateStudentBodyWithElectives.registerStudents(person, personRegistry, academicLevel12));

        List<Person> year13Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
        year13Persons.forEach(person -> GenerateStudentBodyWithElectives.registerStudents(person, personRegistry, academicLevel13));




        Map<Person, ElectiveRanking> personElectiveRankingMap = new HashMap<>();
        Map<Person, List<Course>> year9Electives = Utils.randomiseElectives(year9Persons, randomElectiveSubjects, year9Group, 5, personElectiveRankingMap);
        Map<Person, List<Course>> year10Electives = Utils.randomiseElectives(year10Persons, randomElectiveSubjects, year10Group, 4, personElectiveRankingMap);
        Map<Person, List<Course>> year11Electives = Utils.randomiseElectives(year11Persons, randomElectiveSubjects, year11Group, 4, personElectiveRankingMap);
        Map<Person, List<Course>> year12Electives = Utils.randomiseElectives(year12Persons, randomElectiveSubjects, year12Group, 4, personElectiveRankingMap);
        Map<Person, List<Course>> year13Electives = Utils.randomiseElectives(year13Persons, randomElectiveSubjects, year13Group, 4, personElectiveRankingMap);
        personRegistry.setPersonElectiveRankingMap(personElectiveRankingMap);
        Map<Person, List<Course>> allElectives = new HashMap<>();
        allElectives.putAll(year9Electives);
        allElectives.putAll(year10Electives);
        allElectives.putAll(year11Electives);
        allElectives.putAll(year12Electives);
        allElectives.putAll(year13Electives);



        List<YearGroup> yearGroupList = StudentService.getYearGroups(List.of(7, 8, 9, 10, 11, 12, 13));
        yearGroupList.sort(Comparator.comparing(YearGroup::getAcademicLevel));
        YearGroup yearGroup7 = yearGroupList.get(0);
        YearGroup yearGroup8 = yearGroupList.get(1);
        YearGroup yearGroup9 = yearGroupList.get(2);
        YearGroup yearGroup10 = yearGroupList.get(3);
        YearGroup yearGroup11 = yearGroupList.get(4);
        YearGroup yearGroup12 = yearGroupList.get(5);
        YearGroup yearGroup13 = yearGroupList.get(6);
        List<Person> year7Persons = yearGroup7.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(party -> (Person) party).toList();
        List<Person> year8Persons = yearGroup8.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(party -> (Person) party).toList();
        List<Person> year9Persons = yearGroup9.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(party -> (Person) party).toList();
        List<Person> year10Persons = yearGroup10.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(party -> (Person) party).toList();
        List<Person> year11Persons = yearGroup11.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(party -> (Person) party).toList();
        List<Person> year12Persons = yearGroup12.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(party -> (Person) party).toList();
        List<Person> year13Persons = yearGroup13.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(party -> (Person) party).toList();

        PersonRegistry personRegistry = new PersonRegistry();
        yearGroupList.forEach(
                (yearGroup -> yearGroup.getMembersOfGroup().stream().filter(party -> party instanceof Person)
                        .map(party -> (Person) party)
                        .forEach(person -> personRegistry.addPerson(person, yearGroup.getAcademicLevel()
                                )
                        )
                )
        );
*/
        Session openSession = HibernateDatabaseAccess.getUpdateSession().openSession();

        PersonRegistry personRegistry = new PersonRegistry(openSession);

        // Judd Sandbox Data.
        Cycle juddCycleConstants = openSession.createSelectionQuery("from Cycle", Cycle.class).getSingleResult();
        CoursePresets juddCourses = new JuddCoursePresetsFromDatabase(openSession);
        LessonCycleRegistry cycleRegistry = new LessonCycleRegistry();
        CycleBoxRegistry cycleBoxRegistry = new CycleBoxRegistry();

        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddCycleConstants, cycleRegistry);
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);

        // Generalised Workflow instantiation.
        CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxRegistry);
        juddBoxBuilder.setPersonRegistryReadOnly(personRegistry);
        CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(juddCycleConstants, cycleRegistry, juddCourses, juddFixedCycles, cycleBoxRegistry);

        Groundworks groundworks = new GroundworksByAcademicLevelOnly(juddBoxBuilder, juddCycleFactoryBuilder);

        Map<Person, List<Course>> electiveChoices13 = getElectiveChoices(13);
        Map<Person, List<Course>> electiveChoices12 = getElectiveChoices(12);
        Map<Person, List<Course>> electiveChoices11 = getElectiveChoices(11);
        Map<Person, List<Course>> electiveChoices10 = getElectiveChoices(10);
        Map<Person, List<Course>> electiveChoices9 = getElectiveChoices(9);

        Map<Person, List<Course>> allElectives = new HashMap<>();
        allElectives.putAll(electiveChoices13);
        allElectives.putAll(electiveChoices12);
        allElectives.putAll(electiveChoices11);
        allElectives.putAll(electiveChoices10);
        allElectives.putAll(electiveChoices9);

        groundworks.initializeAcademicLevel(personRegistry.getPersonsInYear(13), juddCourses.getAcademicLevel(13), electiveChoices13.values().stream().toList(), 20);
        groundworks.initializeAcademicLevel(personRegistry.getPersonsInYear(12), juddCourses.getAcademicLevel(12), electiveChoices12.values().stream().toList(), 20);
        groundworks.initializeAcademicLevel(personRegistry.getPersonsInYear(11), juddCourses.getAcademicLevel(11), electiveChoices11.values().stream().toList(), 30);
        groundworks.initializeAcademicLevel(personRegistry.getPersonsInYear(10), juddCourses.getAcademicLevel(10), electiveChoices10.values().stream().toList(), 30);
        groundworks.initializeAcademicLevel(personRegistry.getPersonsInYear(9), juddCourses.getAcademicLevel(9), electiveChoices9.values().stream().toList(), 30);
        groundworks.initializeAcademicLevel(personRegistry.getPersonsInYear(8), juddCourses.getAcademicLevel(8), new ArrayList<>(), 30);
        groundworks.initializeAcademicLevel(personRegistry.getPersonsInYear(7), juddCourses.getAcademicLevel(7), new ArrayList<>(), 30);

        TaskQueueBuilder taskQueueBuilder = new TaskQueueBuilder(cycleBoxRegistry, juddCycleFactoryBuilder.getCycleFactoryRegistry());

        personRegistry.getAcademicLevelYearGroupMap().values().stream().map(YearGroup::getAcademicLevel).forEach(taskQueueBuilder::addAcademicLevel);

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
            personRegistry.getAcademicLevelYearGroupMap().values().stream().map(YearGroup::getAcademicLevel).forEach(preComputedQueueSchoolBuilder::buildCompletedCycles);
            personRegistry.getAllEntries().forEach(preComputedQueueSchoolBuilder::enrollPerson);
        }

        List<SingleLayerCycleBox> singleLayerCycleBoxList = cycleBoxRegistry.getPersonBoxesMap().values().stream().toList();

        GUITest GUITestFrame = new GUITest(juddCycleConstants, singleLayerCycleBoxList, cycleRegistry);

        

        

        if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
            Benchmark.benchmarkFacultySizeEfficiency(new TimetableQuery(juddCycleConstants), cycleRegistry);
            Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);
        }

//        SessionFactory sessionFactory = HibernateDatabaseAccess.getDropAndCreateSession();
//
//        sessionFactory.inTransaction(session -> {
//            persistEntitySource(session, new ArrayList<>(cycleRegistry.getAllLessonCycles()));
//            session.flush();
//
//        });

        openSession.close();

    }

    @NotNull
    private static Map<Person, List<Course>> getElectiveChoices(int yearGroupAcademicLevel) {
        HashMap<Person, List<Course>> personToElectiveCourses = new HashMap<>();
        List<ElectiveRanking> electiveRankings = ElectiveService.getElectiveRankings(yearGroupAcademicLevel);
        electiveRankings.forEach(electiveRanking -> personToElectiveCourses.put(
                electiveRanking.getConsumer(),
                electiveRanking.getListOfActiveElectives().stream().map(Elective::getCourse).toList()));
        return personToElectiveCourses;

    }


}
