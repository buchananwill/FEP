package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.EducationScheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Party.Graph.PartyNode;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Party.Person.PersonNameJoin;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationship;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeClosure;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Poi.Xssf.CourseSummaryXlsxWriter;
import com.futuredyme.Poi.Xssf.OptionsParser;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.JuddGenerators.HierarchyTestGenerator;
import com.futuredyme.Sandbox.JuddGenerators.JuddCourseGenerator;
import com.futuredyme.Sandbox.RandomElectiveSubjects;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import com.futuredyme.ServiceLayers.Utils.GraphDtoUpdater;
import com.futuredyme.ServiceLayers.V1.Services.StudentService;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Hibernate.Create.persistEntityList;

@Component
public class StudentGenerator {

    /*
    1. Retrieve the "student" user role type
    2. Generate a person.
    3. Assign them a student role.
    4? Associate them with a year group
    5? Generate carousel order as per their year groups available options?

    * */

    private final PersonGenerator personGenerator;

    private static final Logger logger = LoggerFactory.getLogger(StudentGenerator.class);
    private static final String optionsFilePath = System.getenv("OPTIONS_FILE_PATH");
    /** If it's Sep-Dec, add 7, otherwise add 6, to determine the graduation reference point. */
    public static final int FURTHEST_GRADUATION_YEAR = LocalDateTime.now().getMonth().getValue() > 8 ? LocalDateTime.now().getYear() + 7 : LocalDateTime.now().getYear() + 6;

    private final SessionFactory sessionFactory;
    private final Map<Integer, KnowledgeLevel> yearGroupServiceCategoryMap = new HashMap<>();

    private final List<PartyNode> partyNodeList = new ArrayList<>();

    private final Map<KnowledgeLevel, WorkTaskType> knowledgeLevelServiceProductTypeHashMap = new HashMap<>();
    private final Map<Integer, Organization> yearGroupCohortMap = new HashMap<>();
    private final Map<Integer, List<Person>> yearGroupPersonCohortMap = new HashMap<>();
    private final Map<Integer, List<ProviderRole>> formGroupMap = new HashMap<>();
    private final List<PartyRoleRelationship> relationshipList = new ArrayList<>();

    private final List<UserRole> allStudents = new ArrayList<>();
    private final List<Person> allStudentPersons = new ArrayList<>();

    private final List<Organization> allOrganizations = new ArrayList<>();

    private final Map<Party, PartyNode> partyNodeMap = new HashMap<>();
    private OrganizationType studentGroupType;
    private int currentYearGroupInit = 0;

    private final AtomicInteger formGroupCounter = new AtomicInteger();
    private OrganizationType yearGroupCohort;
    private final Map<UserRole, CarouselOrder> personElectiveRankingMap = new HashMap<>();
    private JuddCourseCacheFromDatabase juddCourses;

    private UserRoleType studentUserRoleType;

    public StudentGenerator(PersonGenerator personGenerator, SessionFactory sessionFactory) {
        this.personGenerator = personGenerator;

        this.sessionFactory = sessionFactory;
    }

    public void run() {
        try (Session openSession = sessionFactory.openSession()) {
            Transaction transaction = openSession.beginTransaction();

            // Types of Organization already in the database.
            this.studentGroupType = Find.findUniquelyNamedEntityByName(openSession, PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME, OrganizationType.class);
            this.studentUserRoleType = Find.findUniquelyNamedEntityByName(openSession, PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME, UserRoleType.class);
            this.yearGroupCohort = Find.findUniquelyNamedEntityByName(openSession, PartyAndRoleTypes.YEAR_GROUP_COHORT_TYPE_NAME, OrganizationType.class);


            // General Teaching work task type
            List<WorkTaskType> general = openSession.createSelectionQuery("from WorkTaskType spt " +
                            "where spt.knowledgeDomain.name = :general", WorkTaskType.class)
                    .setParameter("general", AcademicConstants.GENERAL)
                    .getResultList();
            general.stream().filter(workTaskType -> !workTaskType.getName().equalsIgnoreCase(AcademicConstants.CAROUSEL_WORK_TASK_TYPE)).forEach(serviceProductType -> knowledgeLevelServiceProductTypeHashMap.put(serviceProductType.getKnowledgeLevel(), serviceProductType));

            // All WorkProjectSchemas
            List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = openSession.createSelectionQuery("from WorkProjectSeriesSchema ", WorkProjectSeriesSchema.class).getResultList();
            juddCourses = new JuddCourseCacheFromDatabase(workProjectSeriesSchemaList);

            // Random Name Generator
            RandomNameGenerator randomNameGenerator = new RandomNameGenerator(openSession);

            // Some number constants
            int numberOfPersonsPerYearLowerSchool = 180;
            int numberOfSixthFormPerYear = 200;


            // Caching the schemas by year group.
            for (int i = 7; i < 14; i++) {
                yearGroupServiceCategoryMap.put(i, juddCourses.getKnowledgeLevel(i));
            }

            for (int i = 7; i < 14; i++) {
                if (i == 12) {
                    getStudentsFromOptionsFile(i, openSession);
                    continue;
                }
                int studentCount = i <= 11 ? numberOfPersonsPerYearLowerSchool : numberOfSixthFormPerYear;
                int entryYear = FURTHEST_GRADUATION_YEAR - i;
                Organization studentYearGroupCohort = new Organization(PartyAndRoleTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort);
                allOrganizations.add(studentYearGroupCohort);
                yearGroupCohortMap.put(i, studentYearGroupCohort);
                List<Person> studentPersons = Utils.generatePersons(studentCount, randomNameGenerator);
                allStudentPersons.addAll(studentPersons);
//                this.generateFormGroups(userRoleList);
                yearGroupPersonCohortMap.put(i, studentPersons);
            }

            persistEntityList(openSession, allOrganizations);
            persistEntityList(openSession, allStudentPersons);
            persistEntityList(openSession, allStudents);
            for (int i = 7; i < 14; i++){
                this.currentYearGroupInit = i;
                if (i == 12)continue;
                List<Person> studentPersons = yearGroupPersonCohortMap.get(i);
                List<UserRole> userRoleList = studentPersons.stream().map(this::registerStudent).toList();
                allStudents.addAll(userRoleList);
                studentPersons.forEach(this::addStudentToCohort);
            };
            // Random Year Subject choices.
            RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);
            persistEntityList(openSession, allStudents);
            persistEntityList(openSession, partyNodeList);
            /*Map<UserPartyRole, List<ServiceProductCycleSchema>> year9Electives = Utils.randomiseElectives(new ArrayList<>(this.getStudentsInCohort(9)), randomElectiveSubjects, integerKnowledgeLevelMap.get(9), 5, personElectiveRankingMap);
            for (int i = 10; i < 14; i++) {
                List<UserPartyRole> userPartyRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                Map<UserPartyRole, List<ServiceProductCycleSchema>> nextElectives = Utils.randomiseElectives(userPartyRoleList, randomElectiveSubjects, integerKnowledgeLevelMap.get(i), 4, personElectiveRankingMap);

            }*/

            List<CarouselGroup> carouselGroupList = new ArrayList<>();

            // Returning this to 4 subjects for everyone but year 9. A-Level no longer 5 blocks.
            for (int i = 9; i < 14; i++) {
                int howMany = i < 11 ? 5 : 4;
                KnowledgeLevel knowledgeLevel = juddCourses.getKnowledgeLevel(i);
                Set<WorkProjectSeriesSchema> optionalCourses = juddCourses.getOptionalCourses(knowledgeLevel);
                CarouselGroup carouselGroup = new CarouselGroup(UUID.randomUUID());
                carouselGroup.setKnowledgeLevel(knowledgeLevel);
                carouselGroupList.add(carouselGroup);
                carouselGroup.setName(getCarouseGroupName(i));
                for (int j = 0; j < howMany; j++) {
                    new Carousel(carouselGroup);
                }
                optionalCourses
                        .forEach(wpss -> new CarouselGroupOption(carouselGroup, wpss));
                if (i == 12)continue;
                List<UserRole> userRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                Map<UserRole, List<WorkProjectSeriesSchema>> nextElectives = Utils.randomiseElectives(userRoleList, randomElectiveSubjects, this.yearGroupServiceCategoryMap.get(i), howMany, personElectiveRankingMap);
            }

            ArrayList<CarouselOrder> carouselOrders = new ArrayList<>(personElectiveRankingMap.values());

            persistEntityList(openSession, carouselGroupList);
            persistEntityList(openSession, carouselOrders);
            persistEntityList(openSession, this.relationshipList);
            persistEntityList(openSession, yearGroupCohortMap.values().stream().toList());
            persistEntityList(openSession, this.formGroupMap.values().stream().flatMap(List::stream).toList());

            openSession.flush();
            transaction.commit();

        }

        for (int i = 9; i < 14; i++) {
            try (Session openSession = sessionFactory.openSession()) {
                Transaction tx = openSession.beginTransaction();
                try{
                    CarouselGroup carouselGroup = openSession.createSelectionQuery("from CarouselGroup c " +
                                    "where c.name = :name", CarouselGroup.class)
                            .setParameter("name", getCarouseGroupName(i))
                            .uniqueResult();
                    ElectiveCarouselOptimisation.initialiseAndPersistCarousels(openSession, FURTHEST_GRADUATION_YEAR - i, i, carouselGroup);
                    openSession.flush();
                    tx.commit();
                }catch (HibernateException e) {
                    System.out.println(e.getMessage());
                    if (tx.isActive()) tx.rollback();
                }

            }
        }

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {

                List<WorkTaskType> allWorkTaskTypes = Find.findAllWorkTaskTypes(session);
                Set<WorkTaskType> superfluousWtt = allWorkTaskTypes.stream()
                        .filter(wtt -> wtt.getWorkProjectSeriesSchemas().isEmpty())
                        .filter(wtt -> wtt.getClosuresAsParent().size() == 1)
                        .collect(Collectors.toSet());
                Set<WorkTaskTypeClosure> workTaskTypeClosures = superfluousWtt.stream().map(WorkTaskType::getAllClosures).flatMap(List::stream).collect(Collectors.toSet());
                GraphDtoUpdater.removeClosuresFromNodeLists(workTaskTypeClosures);
                for (WorkTaskTypeClosure workTaskTypeClosure : workTaskTypeClosures) {
                    session.remove(workTaskTypeClosure);
                }
                for (WorkTaskType workTaskType : superfluousWtt) {
                    session.remove(workTaskType);
                }
                session.flush();
                transaction.commit();
            }catch (Exception e) {
                if (transaction.isActive()) transaction.rollback();
                logger.error(e.getMessage());
            }
        }

        try (Session openSession = sessionFactory.openSession()) {
            List<WorkProjectSeriesSchema> actuallyAllCourses = openSession.createSelectionQuery("from WorkProjectSeriesSchema ", WorkProjectSeriesSchema.class)
                    .getResultList();
            XssfReadWrite xssfReadWrite = XssfReadWrite.openWorkBook(HierarchyTestGenerator.workbookPath);
//            actuallyAllCourses.addAll(carouselMap);
            Map<KnowledgeLevel, List<WorkProjectSeriesSchema>> collect = actuallyAllCourses.stream().collect(Collectors.groupingBy(WorkProjectSeriesSchema::getKnowledgeLevel));
            CourseSummaryXlsxWriter courseSummaryXlsxWriter = new CourseSummaryXlsxWriter(collect, xssfReadWrite);
            courseSummaryXlsxWriter.write();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }





    }

    private static String getCarouseGroupName(int i) {
        return String.format("Year %s", i);
    }

    private void getStudentsFromOptionsFile(int i, Session openSession) {
        this.currentYearGroupInit = i;
        Optional<OptionsParser> optionsParserOptional = OptionsParser.getOptionsParser(optionsFilePath);
        if (optionsParserOptional.isEmpty())
            return;
        OptionsParser optionsParser = optionsParserOptional.get();
        optionsParser.shuffleEachSheet();
        int entryYear = 2030 - i;
        Organization organization = new Organization(PartyAndRoleTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort);
        openSession.persist(organization);
        yearGroupCohortMap.put(i, organization);

        Set<String> allParsedShortCodes = new HashSet<>();

        List<Person> studentPersons = new ArrayList<>();
        List<List<String>> shortCodesList = new ArrayList<>();
        int personCounter = 0;
        while (optionsParser.hasNextCellWithWrapping() && personCounter < 200) {
            List<String> nameList = new ArrayList<>();
            for (int j = 0; j < 2; j++) {
                nameList.add(optionsParser.getNextCellWithWrapping());
            }
            List<String> shortCodeList = new ArrayList<>();
            for (int j = 0; j < 4; j++) {
                if (optionsParser.hasNextCell()) {
                    String nextCell = optionsParser.getNextCell();
                    if (nextCell.equalsIgnoreCase("No")) nextCell = "Ps";
                    String shortCode = JuddCourseGenerator.getShortCodeWithSuffix(i, nextCell);
                    shortCodeList.add(shortCode);
                    allParsedShortCodes.add(shortCode);
                }
            }
            if (!shortCodeList.isEmpty()) {
                shortCodesList.add(shortCodeList);
            }
            Person person = new Person(nameList.get(0), nameList.get(1));
            studentPersons.add(person);
            personCounter++;
        }
        persistEntityList(openSession, studentPersons.stream().map(Person::getPersonNameJoins).flatMap(Collection::stream).map(PersonNameJoin::getPersonName).toList());
        persistEntityList(openSession, studentPersons);

        studentPersons.forEach(this::addStudentToCohort);
        List<UserRole> userRoleList = studentPersons.stream().map(this::registerStudent).toList();
        persistEntityList(openSession, userRoleList);
//        this.generateFormGroups(userRoleList);
//        allStudents.addAll(userRoleList);

        Map<String, WorkProjectSeriesSchema> shortCodeToSchemaMap = juddCourses.getAllCourses().stream().filter(schema -> schema.getWorkTaskType().getKnowledgeLevel().getLevelOrdinal() == i).filter(s -> s.getShortCode() != null).collect(Collectors.toMap(
                WorkProjectSeriesSchema::getShortCode,
                Function.identity()
        ));
        KnowledgeLevel knowledgeLevel = juddCourses.getKnowledgeLevel(i);

        Map<UserRole, List<WorkProjectSeriesSchema>> userRoleListMap = Utils.parseElectives(userRoleList, shortCodesList, knowledgeLevel, personElectiveRankingMap, shortCodeToSchemaMap);

    }

    private void addStudentToCohort(Person person) {
        PartyNode partyNode = new PartyNode(person);
        Organization organization = this.yearGroupCohortMap.get(this.currentYearGroupInit);
        PartyNode partyNodeParent = partyNodeMap.computeIfAbsent(organization, k -> new PartyNode(organization));
        partyNode.attachToParent(partyNodeParent);
        partyNodeList.add(partyNode);
    }

    private UserRole registerStudent(Person person) {
        KnowledgeLevel knowledgeLevel = this.yearGroupServiceCategoryMap.get(this.currentYearGroupInit);

        UserRole userRole = new UserRole(knowledgeLevel.getServiceCategory(), person);
        userRole.setName(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME);
        userRole.setUserRoleType(studentUserRoleType);
        return userRole;

    }
//
//    private void generateFormGroups(List<UserRole> userRoleList) {
//        int formGroupSizeCounter = 0;
//        ProviderRole currentFormGroup = null;
//        List<ProviderRole> formGroupRoleList = new ArrayList<>();
//        List<PartyRoleRelationship> relationshipList = this.relationshipList;
//        for (UserRole userRole : userRoleList) {
//            if (currentFormGroup == null || formGroupSizeCounter >= 30) {
//                currentFormGroup = getNextFormGroup();
//                formGroupRoleList.add(currentFormGroup);
//                formGroupSizeCounter = 0;
//            }
//            KnowledgeLevel knowledgeLevel = yearGroupServiceCategoryMap.get(currentYearGroupInit);
//            WorkTaskType workTaskType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
//            if (workTaskType == null) {
//                System.out.println("Halt, who goes there!");
//                continue;
//            }
//            PartyRoleRelationship partyRoleRelationship = new PartyRoleRelationship(workTaskType, currentFormGroup, userRole);
//            relationshipList.add(partyRoleRelationship);
//            formGroupSizeCounter++;
//        }
//        formGroupMap.put(currentYearGroupInit, formGroupRoleList);
//
//    }

    private List<UserRole> getStudentsInCohort(int cohortInt) {
        Set<Party> personsInCohort = new HashSet<>(getPersonsInCohort(cohortInt));
        return allStudents.stream().filter(userPartyRole -> personsInCohort.contains(userPartyRole.getParty())).toList();
    }
//
//    private ProviderRole getNextFormGroup() {
//        KnowledgeLevel knowledgeLevel = yearGroupServiceCategoryMap.get(currentYearGroupInit);
//        WorkTaskType workTaskType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
//        Organization nextFormGroup = new Organization(String.format("Form Group %s", formGroupCounter.getAndIncrement())).setOrganizationType(studentGroupType);
//        partyNodeMap.put(nextFormGroup, new PartyNode(nextFormGroup));
//        return new ProviderRole(workTaskType.getKnowledgeDomain(), nextFormGroup);
//    }

    private Set<Person> getPersonsInCohort(int cohortYearGroupInt) {
        Organization organization = yearGroupCohortMap.get(cohortYearGroupInt);
        return partyNodeMap.get(organization).getClosuresAsParent().stream().map(Closure::getChild).map(PartyNode::getParty).map(StudentService.convertPartyToPersonOrNull()).collect(Collectors.toSet());
    }



}
