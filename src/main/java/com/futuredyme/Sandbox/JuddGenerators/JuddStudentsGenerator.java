package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Domain.EducationScheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.Data.Generic.CarouselScheduling.CarouselOrder;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyNode;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Roles.ProviderRole;
import com.futuredyme.Data.Generic.Roles.ServiceRequirement;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Poi.Xssf.OptionsParser;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.RandomElectiveSubjects;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.Services.Academic.StudentService;
import com.futuredyme.ServiceLayers.Database.Hibernate.Find;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Database.Hibernate.Create.persistEntityList;

@Component
@Profile("init-judd")
public class JuddStudentsGenerator {

    private static final String optionsFilePath = "D:\\Coding\\FEP\\Other Resources\\Options for Will.xlsx";

    private final SessionFactory sessionFactory;
    private final Map<Integer, KnowledgeLevel> yearGroupServiceCategoryMap = new HashMap<>();

    private final Map<Party, PartyNode> partyNodeMap = new HashMap<>();

    private final Map<KnowledgeLevel, WorkTaskType> knowledgeLevelServiceProductTypeHashMap = new HashMap<>();
    private final Map<Integer, Organization> yearGroupCohortMap = new HashMap<>();
    private final Map<Integer, List<ProviderRole>> formGroupMap = new HashMap<>();
    private final List<PartyRoleRelationship> relationshipList = new ArrayList<>();

    private final List<UserRole> allStudents = new ArrayList<>();
    private OrganizationType studentGroupType;
    private int currentYearGroupInit = 0;

    private final AtomicInteger formGroupCounter = new AtomicInteger();
    private OrganizationType yearGroupCohort;
    private final Map<UserRole, CarouselOrder> personElectiveRankingMap = new HashMap<>();
    private JuddCourseCacheFromDatabase juddCourses;

    public JuddStudentsGenerator(SessionFactory sessionFactory) {

        this.sessionFactory = sessionFactory;
    }

    public void run() {
        try (Session openSession = sessionFactory.openSession()) {
            Transaction transaction = openSession.beginTransaction();


            OrganizationType studentGroupType = Find.findUniquelyNamedEntityByName(openSession, PartyAndRoleTypes.STUDENT_USER_ROLE_NAME, OrganizationType.class);
            yearGroupCohort = Find.findUniquelyNamedEntityByName(openSession, PartyAndRoleTypes.YEAR_GROUP_COHORT_TYPE_NAME, OrganizationType.class);
            PartyRelationshipType yearGroupMembership = Find.findUniquelyNamedEntityByName(openSession, PartyAndRoleTypes.YEAR_GROUP_MEMBERSHIP_TYPE_NAME, PartyRelationshipType.class);


            List<WorkTaskType> general = openSession.createSelectionQuery("from WorkTaskType spt " +
                            "where spt.knowledgeDomain.name = :general", WorkTaskType.class)
                    .setParameter("general", AcademicConstants.GENERAL)
                    .getResultList();
            general.stream().filter(workTaskType -> !workTaskType.getName().equalsIgnoreCase(AcademicConstants.CAROUSEL_WORK_TASK_TYPE)).forEach(serviceProductType -> knowledgeLevelServiceProductTypeHashMap.put(serviceProductType.getKnowledgeLevel(), serviceProductType));

            List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = openSession.createSelectionQuery("from WorkProjectSeriesSchema ", WorkProjectSeriesSchema.class).getResultList();



            this.studentGroupType = studentGroupType;

            RandomNameGenerator randomNameGenerator = new RandomNameGenerator(openSession);

            int numberOfPersonsPerYearLowerSchool = 180;
            int numberOfSixthFormPerYear = 200;

            Map<Integer, KnowledgeLevel> yearGroupServiceCategoryMap = this.yearGroupServiceCategoryMap;
            juddCourses = new JuddCourseCacheFromDatabase(workProjectSeriesSchemaList);
            Map<Integer, Organization> yearGroupCohortMap = this.yearGroupCohortMap;
            List<UserRole> allStudents = this.allStudents;

            for (int i = 7; i < 14; i++) {

            yearGroupServiceCategoryMap.put(i, juddCourses.getKnowledgeLevel(i));

            }

            for (int i = 7; i < 14; i++) {
                if (i == 12) {
                    getStudentsFromOptionsFile(i, openSession);
                    continue;
                }
                this.currentYearGroupInit = i;
                int studentCount = i <= 11 ? numberOfPersonsPerYearLowerSchool : numberOfSixthFormPerYear;
                int entryYear = 2030 - i;
                yearGroupCohortMap.put(i, new Organization(PartyAndRoleTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort));
                List<Person> studentPersons = Utils.generatePersons(studentCount, randomNameGenerator);
                persistEntityList(openSession, studentPersons);
                openSession.persist(yearGroupCohortMap.get(i));
                studentPersons.forEach(this::addStudentToCohort);
                List<UserRole> userRoleList = studentPersons.stream().map(this::registerStudent).toList();
                this.generateFormGroups(userRoleList);
                allStudents.addAll(userRoleList);
            }

            persistEntityList(openSession, allStudents);

            // Random Year Subject choices.
            RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);

            /*Map<UserPartyRole, List<ServiceProductCycleSchema>> year9Electives = Utils.randomiseElectives(new ArrayList<>(this.getStudentsInCohort(9)), randomElectiveSubjects, yearGroupServiceCategoryMap.get(9), 5, personElectiveRankingMap);
            for (int i = 10; i < 14; i++) {
                List<UserPartyRole> userPartyRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                Map<UserPartyRole, List<ServiceProductCycleSchema>> nextElectives = Utils.randomiseElectives(userPartyRoleList, randomElectiveSubjects, yearGroupServiceCategoryMap.get(i), 4, personElectiveRankingMap);

            }*/

            // Returning this to 4 subjects for everyone but year 9. A-Level no longer 5 blocks.
            for (int i = 9; i < 14; i++) {
                if (i == 12)continue;
                List<UserRole> userRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                int howMany = i == 9 ? 5 : 4;
                Map<UserRole, List<WorkProjectSeriesSchema>> nextElectives = Utils.randomiseElectives(userRoleList, randomElectiveSubjects, yearGroupServiceCategoryMap.get(i), howMany, personElectiveRankingMap);

            }

            ArrayList<CarouselOrder> carouselOrders = new ArrayList<>(personElectiveRankingMap.values());


            persistEntityList(openSession, carouselOrders);
            persistEntityList(openSession, allStudents);
            persistEntityList(openSession, this.relationshipList);
            persistEntityList(openSession, yearGroupCohortMap.values().stream().toList());
            persistEntityList(openSession, this.formGroupMap.values().stream().flatMap(List::stream).toList());


            for (int i = 9; i < 14; i++) {
                ElectiveCarouselOptimisation.initialiseAndPersistCarousels(openSession, yearGroupServiceCategoryMap.get(i));
            }
            openSession.flush();
            transaction.commit();

        }




    }

    private void getStudentsFromOptionsFile(int i, Session openSession) {
        this.currentYearGroupInit = i;
        Optional<OptionsParser> optionsParserOptional = OptionsParser.getOptionsParser(optionsFilePath);
        if (optionsParserOptional.isEmpty())
            return;
        OptionsParser optionsParser = optionsParserOptional.get();
        optionsParser.shuffleEachSheet();
        int entryYear = 2030 - i;
        yearGroupCohortMap.put(i, new Organization(PartyAndRoleTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort));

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
        persistEntityList(openSession, studentPersons);
        openSession.persist(yearGroupCohortMap.get(i));
        studentPersons.forEach(this::addStudentToCohort);
        List<UserRole> userRoleList = studentPersons.stream().map(this::registerStudent).toList();
        this.generateFormGroups(userRoleList);
        allStudents.addAll(userRoleList);

        Map<String, WorkProjectSeriesSchema> shortCodeToSchemaMap = juddCourses.getAllCourses().stream().filter(schema -> schema.getWorkTaskType().getKnowledgeLevel().getLevelOrdinal() == i).filter(s -> s.getShortCode() != null).collect(Collectors.toMap(
                WorkProjectSeriesSchema::getShortCode,
                Function.identity()
        ));
        KnowledgeLevel knowledgeLevel = juddCourses.getKnowledgeLevel(i);

        Map<UserRole, List<WorkProjectSeriesSchema>> userRoleListMap = Utils.parseElectives(userRoleList, shortCodesList, knowledgeLevel, personElectiveRankingMap, shortCodeToSchemaMap);
    }

    private void addStudentToCohort(Person person) {
        PartyNode partyNode = partyNodeMap.computeIfAbsent(person, k -> new PartyNode(person));
        Organization organization = this.yearGroupCohortMap.get(this.currentYearGroupInit);
        PartyNode partyNodeParent = partyNodeMap.computeIfAbsent(organization, k -> new PartyNode(organization));
        partyNode.attachToParent(partyNodeParent);
    }

    private UserRole registerStudent(Person person) {
        KnowledgeLevel knowledgeLevel = this.yearGroupServiceCategoryMap.get(this.currentYearGroupInit);
        WorkTaskType workTaskType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
        UserRole userRole = new UserRole(workTaskType.getServiceCategory(), person)
                .setName(PartyAndRoleTypes.STUDENT_USER_ROLE_NAME);
        userRole.getServiceRequirements().add(new ServiceRequirement(knowledgeLevel, workTaskType.getKnowledgeDomain(), userRole));

        return userRole;

    }

    private void generateFormGroups(List<UserRole> userRoleList) {
        int formGroupSizeCounter = 0;
        ProviderRole currentFormGroup = null;
        List<ProviderRole> formGroupRoleList = new ArrayList<>();
        List<PartyRoleRelationship> relationshipList = this.relationshipList;
        for (UserRole userRole : userRoleList) {
            if (currentFormGroup == null || formGroupSizeCounter >= 30) {
                currentFormGroup = getNextFormGroup();
                formGroupRoleList.add(currentFormGroup);
                formGroupSizeCounter = 0;
            }
            KnowledgeLevel knowledgeLevel = yearGroupServiceCategoryMap.get(currentYearGroupInit);
            WorkTaskType workTaskType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
            if (workTaskType == null) {
                System.out.println("Halt, who goes there!");
                continue;
            }
            PartyRoleRelationship partyRoleRelationship = new PartyRoleRelationship(workTaskType, currentFormGroup, userRole);
            relationshipList.add(partyRoleRelationship);
            formGroupSizeCounter++;
        }
        formGroupMap.put(currentYearGroupInit, formGroupRoleList);

    }

    private List<UserRole> getStudentsInCohort(int cohortInt) {
        Set<Party> personsInCohort = new HashSet<>(getPersonsInCohort(cohortInt));
        return allStudents.stream().filter(userPartyRole -> personsInCohort.contains(userPartyRole.getParty())).toList();
    }

    private ProviderRole getNextFormGroup() {
        KnowledgeLevel knowledgeLevel = yearGroupServiceCategoryMap.get(currentYearGroupInit);
        WorkTaskType workTaskType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
        Organization nextFormGroup = new Organization(String.format("Form Group %s", formGroupCounter.getAndIncrement())).setOrganizationType(studentGroupType);
        partyNodeMap.put(nextFormGroup, new PartyNode(nextFormGroup));
        return new ProviderRole(workTaskType.getKnowledgeDomain(), nextFormGroup);
    }

    private Set<Person> getPersonsInCohort(int cohortYearGroupInt) {
        Organization organization = yearGroupCohortMap.get(cohortYearGroupInt);
        return partyNodeMap.get(organization).getClosuresAsParent().stream().map(Closure::getChild).map(PartyNode::getParty).map(StudentService.convertPartyToPersonOrNull()).collect(Collectors.toSet());
    }



}
