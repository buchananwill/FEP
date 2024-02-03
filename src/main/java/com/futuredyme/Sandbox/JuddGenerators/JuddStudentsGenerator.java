package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.DomainData.EducationScheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Party.Organization;
import com.futuredyme.GenericData.PhysicalEntities.Party.OrganizationType;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrder;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.RandomElectiveSubjects;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.StudentService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.GenericData.PhysicalEntities.TestPersistence.persistEntityList;

@Component
@Profile("init")
public class JuddStudentsGenerator {

    private final SessionFactory sessionFactory;
    private final Map<Integer, KnowledgeLevel> yearGroupServiceCategoryMap = new HashMap<>();

    private final Map<KnowledgeLevel, ServiceProductType> knowledgeLevelServiceProductTypeHashMap = new HashMap<>();
    private final Map<Integer, Organization> yearGroupCohortMap = new HashMap<>();
    private final Map<Integer, List<ProviderRole>> formGroupMap = new HashMap<>();
    private final List<PartyRoleRelationship> relationshipList = new ArrayList<>();

    private final List<UserRole> allStudents = new ArrayList<>();
    private OrganizationType studentGroupType;
    private int currentYearGroupInit = 0;

    public JuddStudentsGenerator(SessionFactory sessionFactory) {

        this.sessionFactory = sessionFactory;
    }

    public void run() {
        try (Session openSession = sessionFactory.openSession()) {
            Transaction transaction = openSession.beginTransaction();


            OrganizationType studentGroupType = HibernateQuery.findUniquelyNamedEntityByName(openSession, PartyTypes.STUDENT_USER_ROLE_NAME, OrganizationType.class);
            OrganizationType yearGroupCohort = HibernateQuery.findUniquelyNamedEntityByName(openSession, PartyTypes.YEAR_GROUP_COHORT_TYPE_NAME, OrganizationType.class);
            PartyRelationshipType yearGroupMembership = HibernateQuery.findUniquelyNamedEntityByName(openSession, PartyTypes.YEAR_GROUP_MEMBERSHIP_TYPE_NAME, PartyRelationshipType.class);



            openSession.createSelectionQuery("from ServiceProductType spt " +
                            "where spt.knowledgeDomain.name = :general", ServiceProductType.class)
                    .setParameter("general", AcademicConstants.GENERAL)
                    .getResultList()
                    .forEach(serviceProductType -> knowledgeLevelServiceProductTypeHashMap.put(serviceProductType.getKnowledgeLevel(), serviceProductType));

            List<ServiceProductSeriesSchema> serviceProductSeriesSchemaList = openSession.createSelectionQuery("from ServiceProductSeriesSchema ", ServiceProductSeriesSchema.class).getResultList();



            this.studentGroupType = studentGroupType;

            RandomNameGenerator randomNameGenerator = new RandomNameGenerator(openSession);

            int numberOfPersonsPerYearLowerSchool = 180;
            int numberOfSixthFormPerYear = 280;

            Map<Integer, KnowledgeLevel> yearGroupServiceCategoryMap = this.yearGroupServiceCategoryMap;
            JuddCourseCacheFromDatabase juddCourses = new JuddCourseCacheFromDatabase(serviceProductSeriesSchemaList);
            Map<Integer, Organization> yearGroupCohortMap = this.yearGroupCohortMap;
            List<UserRole> allStudents = this.allStudents;

            for (int i = 7; i < 14; i++) {

            yearGroupServiceCategoryMap.put(i,juddCourses.getKnowledgeLevel(i));

            }

            for (int i = 7; i < 14; i++) {
                this.currentYearGroupInit = i;
                int studentCount = i <= 11 ? numberOfPersonsPerYearLowerSchool : numberOfSixthFormPerYear;
                int entryYear = 2030 - i;
                yearGroupCohortMap.put(i, new Organization(yearGroupMembership, PartyTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort));
                List<Person> studentPersons = Utils.generatePersons(studentCount, randomNameGenerator);
                persistEntityList(openSession, studentPersons);
                studentPersons.forEach(this::addStudentToCohort);
                List<UserRole> userRoleList = studentPersons.stream().map(this::registerStudent).toList();
                this.generateFormGroups(userRoleList);
                allStudents.addAll(userRoleList);
            }

            persistEntityList(openSession, allStudents);

            // Random Year Subject choices.
            RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);

            Map<UserRole, CarouselOrder> personElectiveRankingMap = new HashMap<>();
            /*Map<UserPartyRole, List<ServiceProductCycleSchema>> year9Electives = Utils.randomiseElectives(new ArrayList<>(this.getStudentsInCohort(9)), randomElectiveSubjects, yearGroupServiceCategoryMap.get(9), 5, personElectiveRankingMap);
            for (int i = 10; i < 14; i++) {
                List<UserPartyRole> userPartyRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                Map<UserPartyRole, List<ServiceProductCycleSchema>> nextElectives = Utils.randomiseElectives(userPartyRoleList, randomElectiveSubjects, yearGroupServiceCategoryMap.get(i), 4, personElectiveRankingMap);

            }*/

            for (int i = 9; i < 14; i++) {
                List<UserRole> userRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                int howMany = i == 10 || i == 11 ? 4 : 5;
                Map<UserRole, List<ServiceProductSeriesSchema>> nextElectives = Utils.randomiseElectives(userRoleList, randomElectiveSubjects, yearGroupServiceCategoryMap.get(i), howMany, personElectiveRankingMap);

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

    private void addStudentToCohort(Person person) {
        this.yearGroupCohortMap.get(this.currentYearGroupInit).addGroupMember(person);
    }

    private UserRole registerStudent(Person person) {
        KnowledgeLevel knowledgeLevel = this.yearGroupServiceCategoryMap.get(this.currentYearGroupInit);
        ServiceProductType serviceProductType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
        UserRole userRole = new UserRole(serviceProductType.getServiceCategory(), person)
                .setName(PartyTypes.STUDENT_USER_ROLE_NAME);
        userRole.getServiceRequirements().add(new ServiceRequirement(knowledgeLevel, serviceProductType.getKnowledgeDomain(), userRole));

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
            ServiceProductType serviceProductType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
            if (serviceProductType == null) {
                System.out.println("Halt, who goes there!");
            }
            PartyRoleRelationship partyRoleRelationship = new PartyRoleRelationship(serviceProductType, currentFormGroup, userRole);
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
        ServiceProductType serviceProductType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
        return new ProviderRole(serviceProductType.getKnowledgeDomain(), new Organization("Form Group").setPartyGroupType(studentGroupType));
    }

    private Set<Person> getPersonsInCohort(int cohortYearGroupInt) {
        return yearGroupCohortMap.get(cohortYearGroupInt).getMembersOfGroup().stream().map(StudentService.convertPartyToPersonOrNull()).collect(Collectors.toSet());
    }



}
