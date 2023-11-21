package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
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

    private Map<ServiceProductType, ServiceRoleType> yearGroupCategoryToRoleTypeMap = new HashMap<>();
    private final List<UserPartyRole> allStudents = new ArrayList<>();
    private ServiceRoleType formGroup;
    private ServiceRoleType educationServiceRoleType;
    private PartyGroupType studentGroupType;
    private PartyGroupType yearGroupCohort;
    private PartyRelationshipType membershipRelationship;
    private int currentYearGroupInit = 0;
    private ServiceProductType studentWelfare;

    public JuddStudentsGenerator(SessionFactory sessionFactory) {

        this.sessionFactory = sessionFactory;
    }

    public void run() {
        try (Session openSession = sessionFactory.openSession()) {
            Transaction transaction = openSession.beginTransaction();

            ServiceRoleType serviceRoleTypeOfEducation = AcademicDataService.getUniquelyNamedEntityByName(openSession, AcademicTypes.EDUCATION_TYPE_NAME, ServiceRoleType.class);
            ServiceRoleType serviceRoleTypeOfFormGroup = AcademicDataService.getUniquelyNamedEntityByName(openSession, PartyTypes.FORM_GROUP_ROLE_TYPE_NAME, ServiceRoleType.class);
            PartyGroupType studentGroupType = AcademicDataService.getUniquelyNamedEntityByName(openSession, PartyTypes.STUDENT_USER_ROLE_NAME, PartyGroupType.class);
            PartyGroupType yearGroupCohort = AcademicDataService.getUniquelyNamedEntityByName(openSession, PartyTypes.YEAR_GROUP_COHORT_TYPE_NAME, PartyGroupType.class);
            PartyRelationshipType yearGroupMembership = AcademicDataService.getUniquelyNamedEntityByName(openSession, PartyTypes.YEAR_GROUP_MEMBERSHIP_TYPE_NAME, PartyRelationshipType.class);
            this.studentWelfare = AcademicDataService.getUniquelyNamedEntityByName(openSession, AcademicTypes.STUDENT_WELFARE, ServiceProductType.class);

            this.yearGroupCategoryToRoleTypeMap = openSession.createSelectionQuery("from ServiceRoleType srt " +
                            "where srt.serviceProductType.knowledgeDomain.name = :secondaryEducation", ServiceRoleType.class)
                    .setParameter("secondaryEducation", AcademicTypes.SECONDARY_EDUCATION)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(
                            ServiceRoleType::getServiceProductType,
                            Function.identity()
                    ));

            yearGroupCategoryToRoleTypeMap.keySet().forEach(serviceProductType -> knowledgeLevelServiceProductTypeHashMap.put(serviceProductType.getKnowledgeLevel(), serviceProductType));

            List<ServiceProductCycleSchema> serviceProductCycleSchemaList = openSession.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).getResultList();


            this.educationServiceRoleType = serviceRoleTypeOfEducation;
            this.formGroup = serviceRoleTypeOfFormGroup;
            this.studentGroupType = studentGroupType;
            this.yearGroupCohort = yearGroupCohort;
            this.membershipRelationship = yearGroupMembership;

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
            Map<UserPartyRole, List<ServiceProductCycleSchema>> year9Electives = Utils.randomiseElectives(new ArrayList<>(this.getStudentsInCohort(9)), randomElectiveSubjects, yearGroupServiceCategoryMap.get(9), 5, personElectiveRankingMap);
            for (int i = 10; i < 14; i++) {
                List<UserPartyRole> userPartyRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                Map<UserPartyRole, List<ServiceProductCycleSchema>> nextElectives = Utils.randomiseElectives(userPartyRoleList, randomElectiveSubjects, yearGroupServiceCategoryMap.get(i), 4, personElectiveRankingMap);

            }

            ArrayList<ServiceProductCycleOrder> serviceProductCycleOrders = new ArrayList<>(personElectiveRankingMap.values());

//            persistEntitySource(openSession, yearGroups);
            persistEntityList(openSession, serviceProductCycleOrders);
            persistEntityList(openSession, allStudents);
            persistEntityList(openSession, this.relationshipList);
            persistEntityList(openSession, yearGroupCohortMap.values().stream().toList());
            persistEntityList(openSession, this.formGroupMap.values().stream().flatMap(List::stream).toList());
//            persistEntitySource(openSession, personCache.getUserRoleTypesMap().values().stream().toList());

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
        KnowledgeLevel knowledgeDomain = this.yearGroupServiceCategoryMap.get(this.currentYearGroupInit);
        ServiceRoleType serviceRoleType = yearGroupCategoryToRoleTypeMap.get(knowledgeLevelServiceProductTypeHashMap.get(knowledgeDomain));
        return new UserPartyRole()
                .setServiceRoleType(serviceRoleType)
                .setPartyAssignedToRole(person)
                .setName(PartyTypes.STUDENT_USER_ROLE_NAME);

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
            PartyRoleRelationship partyRoleRelationship = new PartyRoleRelationship(studentWelfare, currentFormGroup, userPartyRole);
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
        return new ProviderPartyRole(formGroup)
                .setServiceRoleType(educationServiceRoleType)
                .setPartyAssignedToRole(new PartyGroup("Form Group").setPartyGroupType(studentGroupType));
    }

    private Set<Person> getPersonsInCohort(int cohortYearGroupInt) {
        return yearGroupCohortMap.get(cohortYearGroupInt).getMembersOfGroup().stream().map(StudentService.convertPartyToPersonOrNull()).collect(Collectors.toSet());
    }



}
