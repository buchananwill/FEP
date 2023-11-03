package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder.ServiceProductCycleOrder;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.REST.AcademicScheduling.Services.AcademicDataService;
import com.futuredyme.REST.AcademicScheduling.Services.StudentService;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntityList;
import static com.futuredyme.Sandbox.CoreTypes.*;

public class JuddStudentsGenerator {


    private final ServiceRoleType formGroup;
    private final ServiceRoleType educationServiceRoleType;
    private final PartyGroupType studentGroupType;
    private final PartyGroupType yearGroupCohort;
    private final PartyRoleRelationshipType pastoralCareRelationship;
    private final PartyRelationshipType membershipRelationship;
    private final Map<Integer, ServiceProductGroup> serviceProductGroupMap = new HashMap<>();
    private final Map<Integer, PartyGroup> yearGroupCohortMap = new HashMap<>();
    private final Map<Integer, List<ProviderPartyRole>> formGroupMap = new HashMap<>();
    private final List<PartyRoleRelationship> relationshipList = new ArrayList<>();
    private final List<UserPartyRole> allStudents = new ArrayList<>();

    private int currentYearGroupInit = 0;

    public JuddStudentsGenerator(ServiceRoleType educationServiceRoleType, ServiceRoleType formGroup, PartyGroupType studentGroupType, PartyGroupType yearGroupCohort, PartyRoleRelationshipType pastoralCareRelationship, PartyRelationshipType membershipRelationship) {
        this.educationServiceRoleType = educationServiceRoleType;
        this.formGroup = formGroup;
        this.studentGroupType = studentGroupType;
        this.yearGroupCohort = yearGroupCohort;
        this.pastoralCareRelationship = pastoralCareRelationship;
        this.membershipRelationship = membershipRelationship;
    }

    public static void main(String[] args) {
        try (Session openSession = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            openSession.beginTransaction();

            ServiceRoleType serviceRoleTypeOfEducation = AcademicDataService.getUniquelyNamedEntityByName(openSession, EDUCATION_SERVICE_ROLE_TYPE, ServiceRoleType.class);
            ServiceRoleType serviceRoleTypeOfFormGroup = AcademicDataService.getUniquelyNamedEntityByName(openSession, FORM_GROUP_ROLE_TYPE_NAME, ServiceRoleType.class);
            PartyGroupType studentGroupType = AcademicDataService.getUniquelyNamedEntityByName(openSession, STUDENT_USER_ROLE_NAME, PartyGroupType.class);
            PartyGroupType yearGroupCohort = AcademicDataService.getUniquelyNamedEntityByName(openSession, YEAR_GROUP_COHORT_TYPE_NAME, PartyGroupType.class);
            PartyRelationshipType yearGroupMembership = AcademicDataService.getUniquelyNamedEntityByName(openSession, YEAR_GROUP_MEMBERSHIP_TYPE_NAME, PartyRelationshipType.class);
            PartyRoleRelationshipType pastoralCareRelationship = AcademicDataService.getUniquelyNamedEntityByName(openSession, PASTORAL_CARE_SERVICE_ROLE_TYPE, PartyRoleRelationshipType.class);

            JuddStudentsGenerator studentsGenerator = new JuddStudentsGenerator(
                    serviceRoleTypeOfEducation,
                    serviceRoleTypeOfFormGroup,
                    studentGroupType,
                    yearGroupCohort, pastoralCareRelationship,
                    yearGroupMembership);

            RandomNameGenerator randomNameGenerator = new RandomNameGenerator(openSession);

            int numberOfPersonsPerYearLowerSchool = 180;
            int numberOfSixthFormPerYear = 280;

            JuddCoursePresetsFromDatabase juddCourses = new JuddCoursePresetsFromDatabase(openSession);
            Map<Integer, ServiceProductGroup> serviceProductGroupMap = studentsGenerator.serviceProductGroupMap;
            Map<Integer, PartyGroup> yearGroupCohortMap = studentsGenerator.yearGroupCohortMap;
            List<UserPartyRole> allStudents = studentsGenerator.allStudents;
            for (int i = 7; i < 14; i++) {
                studentsGenerator.currentYearGroupInit = i;
                int studentCount = i <= 11 ? numberOfPersonsPerYearLowerSchool : numberOfSixthFormPerYear;
                int entryYear = 2030 - i;
                serviceProductGroupMap.put(i, juddCourses.getServiceProductGroup(i));
                yearGroupCohortMap.put(i, new PartyGroup(yearGroupMembership, ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort));
                List<Person> studentPersons = Utils.generatePersons(studentCount, randomNameGenerator);
                persistEntityList(openSession, studentPersons);
                studentPersons.forEach(studentsGenerator::addStudentToCohort);
                List<UserPartyRole> userPartyRoleList = studentPersons.stream().map(studentsGenerator::registerStudent).toList();
                studentsGenerator.generateFormGroups(userPartyRoleList);
                allStudents.addAll(userPartyRoleList);
            }

            persistEntityList(openSession, allStudents);



//

            // Random Year Subject choices.
            RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);



            Map<UserPartyRole, ServiceProductCycleOrder> personElectiveRankingMap = new HashMap<>();
            Map<UserPartyRole, List<ServiceProductCycleSchema>> year9Electives = Utils.randomiseElectives(new ArrayList<>(studentsGenerator.getStudentsInCohort(9)), randomElectiveSubjects, serviceProductGroupMap.get(9), 5, personElectiveRankingMap);
            for (int i = 10; i < 14; i++) {
                List<UserPartyRole> userPartyRoleList = new ArrayList<>(studentsGenerator.getStudentsInCohort(i));
                Map<UserPartyRole, List<ServiceProductCycleSchema>> nextElectives = Utils.randomiseElectives(userPartyRoleList, randomElectiveSubjects, serviceProductGroupMap.get(i), 4, personElectiveRankingMap);

            }



            ArrayList<ServiceProductCycleOrder> serviceProductCycleOrders = new ArrayList<>(personElectiveRankingMap.values());


//            persistEntitySource(openSession, yearGroups);
            persistEntityList(openSession, serviceProductCycleOrders);
            persistEntityList(openSession, allStudents);
            persistEntityList(openSession, studentsGenerator.relationshipList);
            persistEntityList(openSession, yearGroupCohortMap.values().stream().toList());
            persistEntityList(openSession, studentsGenerator.formGroupMap.values().stream().flatMap(List::stream).toList());
//            persistEntitySource(openSession, personCache.getUserRoleTypesMap().values().stream().toList());
            openSession.flush();

        }
    }

    private UserPartyRole registerStudent(Person person) {

        return new UserPartyRole().setPartyRoleType(this.educationServiceRoleType).setPartyAssignedToRole(person).setRoleName(STUDENT_USER_ROLE_NAME);

    }

    private void addStudentToCohort(Person person) {
        this.yearGroupCohortMap.get(this.currentYearGroupInit).addGroupMember(person);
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
            PartyRoleRelationship partyRoleRelationship = new PartyRoleRelationship(FORM_GROUP_MEMBERSHIP_ROLE_RELATIONSHIP_NAME).setPartyRoleRelationshipType(pastoralCareRelationship).setFromPartyRole(currentFormGroup).setToPartyRole(userPartyRole);
            relationshipList.add(partyRoleRelationship);
            formGroupSizeCounter++;
        }
        formGroupMap.put(currentYearGroupInit, formGroupRoleList);

    }

    private ProviderPartyRole getNextFormGroup() {
        return new ProviderPartyRole(formGroup).setPartyAssignedToRole(new PartyGroup("Form Group").setPartyGroupType(studentGroupType));
    }

    private Set<Person> getPersonsInCohort(int cohortYearGroupInt) {
        return yearGroupCohortMap.get(cohortYearGroupInt).getMembersOfGroup().stream().map(StudentService.convertPartyToPersonOrNull()).collect(Collectors.toSet());
    }

    private List<UserPartyRole> getStudentsInCohort(int cohortInt) {
        Set<Party> personsInCohort = new HashSet<>(getPersonsInCohort(cohortInt));
        return allStudents.stream().filter(userPartyRole -> personsInCohort.contains(userPartyRole.getPartyAssignedToRole())).toList();
    }

}
