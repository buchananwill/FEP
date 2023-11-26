package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntityList;

@Component
public class JuddStudentsGenerator {

    private final SessionFactory sessionFactory;
    private final Map<Integer, KnowledgeLevel> yearGroupServiceCategoryMap = new HashMap<>();

    private final Map<KnowledgeLevel, ServiceProductType> knowledgeLevelServiceProductTypeHashMap = new HashMap<>();
    private final Map<Integer, PartyGroup> yearGroupCohortMap = new HashMap<>();
    private final Map<Integer, List<ProviderPartyRole>> formGroupMap = new HashMap<>();
    private final List<PartyRoleRelationship> relationshipList = new ArrayList<>();

    private final List<UserPartyRole> allStudents = new ArrayList<>();
    private PartyGroupType studentGroupType;
    private int currentYearGroupInit = 0;

    public JuddStudentsGenerator(SessionFactory sessionFactory) {

        this.sessionFactory = sessionFactory;
    }

    public void run() {
        try (Session openSession = sessionFactory.openSession()) {
            Transaction transaction = openSession.beginTransaction();


            PartyGroupType studentGroupType = AcademicDataService.getUniquelyNamedEntityByName(openSession, PartyTypes.STUDENT_USER_ROLE_NAME, PartyGroupType.class);
            PartyGroupType yearGroupCohort = AcademicDataService.getUniquelyNamedEntityByName(openSession, PartyTypes.YEAR_GROUP_COHORT_TYPE_NAME, PartyGroupType.class);
            PartyRelationshipType yearGroupMembership = AcademicDataService.getUniquelyNamedEntityByName(openSession, PartyTypes.YEAR_GROUP_MEMBERSHIP_TYPE_NAME, PartyRelationshipType.class);



            openSession.createSelectionQuery("from ServiceProductType spt " +
                            "where spt.knowledgeDomain.name = :general", ServiceProductType.class)
                    .setParameter("general", AcademicConstants.GENERAL)
                    .getResultList()
                    .forEach(serviceProductType -> knowledgeLevelServiceProductTypeHashMap.put(serviceProductType.getKnowledgeLevel(), serviceProductType));

            List<ServiceProductCycleSchema> serviceProductCycleSchemaList = openSession.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).getResultList();



            this.studentGroupType = studentGroupType;

            RandomNameGenerator randomNameGenerator = new RandomNameGenerator(openSession);

            int numberOfPersonsPerYearLowerSchool = 180;
            int numberOfSixthFormPerYear = 280;

            Map<Integer, KnowledgeLevel> yearGroupServiceCategoryMap = this.yearGroupServiceCategoryMap;
            JuddCourseCacheFromDatabase juddCourses = new JuddCourseCacheFromDatabase(serviceProductCycleSchemaList);
            Map<Integer, PartyGroup> yearGroupCohortMap = this.yearGroupCohortMap;
            List<UserPartyRole> allStudents = this.allStudents;

            for (int i = 7; i < 14; i++) {

            yearGroupServiceCategoryMap.put(i,juddCourses.getKnowledgeLevel(i));

            }

            for (int i = 7; i < 14; i++) {
                this.currentYearGroupInit = i;
                int studentCount = i <= 11 ? numberOfPersonsPerYearLowerSchool : numberOfSixthFormPerYear;
                int entryYear = 2030 - i;
                yearGroupCohortMap.put(i, new PartyGroup(yearGroupMembership, PartyTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort));
                List<Person> studentPersons = Utils.generatePersons(studentCount, randomNameGenerator);
                persistEntityList(openSession, studentPersons);
                studentPersons.forEach(this::addStudentToCohort);
                List<UserPartyRole> userPartyRoleList = studentPersons.stream().map(this::registerStudent).toList();
                this.generateFormGroups(userPartyRoleList);
                allStudents.addAll(userPartyRoleList);
            }

            persistEntityList(openSession, allStudents);

            // Random Year Subject choices.
            RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);

            Map<UserPartyRole, ServiceProductCycleOrder> personElectiveRankingMap = new HashMap<>();
            /*Map<UserPartyRole, List<ServiceProductCycleSchema>> year9Electives = Utils.randomiseElectives(new ArrayList<>(this.getStudentsInCohort(9)), randomElectiveSubjects, yearGroupServiceCategoryMap.get(9), 5, personElectiveRankingMap);
            for (int i = 10; i < 14; i++) {
                List<UserPartyRole> userPartyRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                Map<UserPartyRole, List<ServiceProductCycleSchema>> nextElectives = Utils.randomiseElectives(userPartyRoleList, randomElectiveSubjects, yearGroupServiceCategoryMap.get(i), 4, personElectiveRankingMap);

            }*/

            for (int i = 9; i < 14; i++) {
                List<UserPartyRole> userPartyRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                int howMany = i == 10 || i == 11 ? 4 : 5;
                Map<UserPartyRole, List<ServiceProductCycleSchema>> nextElectives = Utils.randomiseElectives(userPartyRoleList, randomElectiveSubjects, yearGroupServiceCategoryMap.get(i), howMany, personElectiveRankingMap);

            }

            ArrayList<ServiceProductCycleOrder> serviceProductCycleOrders = new ArrayList<>(personElectiveRankingMap.values());


            persistEntityList(openSession, serviceProductCycleOrders);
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

    private UserPartyRole registerStudent(Person person) {
        KnowledgeLevel knowledgeLevel = this.yearGroupServiceCategoryMap.get(this.currentYearGroupInit);
        ServiceProductType serviceProductType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
        UserPartyRole userPartyRole = new UserPartyRole(serviceProductType.getServiceCategory(), person)
                .setName(PartyTypes.STUDENT_USER_ROLE_NAME);
        userPartyRole.getServiceRequirements().add(new ServiceRequirement(knowledgeLevel, serviceProductType.getKnowledgeDomain(), userPartyRole));

        return userPartyRole;

    }

    private void generateFormGroups(List<UserPartyRole> userPartyRoleList) {
        int formGroupSizeCounter = 0;
        ProviderPartyRole currentFormGroup = null;
        List<ProviderPartyRole> formGroupRoleList = new ArrayList<>();
        List<PartyRoleRelationship> relationshipList = this.relationshipList;
        for (UserPartyRole userPartyRole : userPartyRoleList) {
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
            PartyRoleRelationship partyRoleRelationship = new PartyRoleRelationship(serviceProductType, currentFormGroup, userPartyRole);
            relationshipList.add(partyRoleRelationship);
            formGroupSizeCounter++;
        }
        formGroupMap.put(currentYearGroupInit, formGroupRoleList);

    }

    private List<UserPartyRole> getStudentsInCohort(int cohortInt) {
        Set<Party> personsInCohort = new HashSet<>(getPersonsInCohort(cohortInt));
        return allStudents.stream().filter(userPartyRole -> personsInCohort.contains(userPartyRole.getPartyAssignedToRole())).toList();
    }

    private ProviderPartyRole getNextFormGroup() {
        KnowledgeLevel knowledgeLevel = yearGroupServiceCategoryMap.get(currentYearGroupInit);
        ServiceProductType serviceProductType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
        return new ProviderPartyRole(serviceProductType.getKnowledgeDomain(), new PartyGroup("Form Group").setPartyGroupType(studentGroupType));
    }

    private Set<Person> getPersonsInCohort(int cohortYearGroupInt) {
        return yearGroupCohortMap.get(cohortYearGroupInt).getMembersOfGroup().stream().map(StudentService.convertPartyToPersonOrNull()).collect(Collectors.toSet());
    }



}
