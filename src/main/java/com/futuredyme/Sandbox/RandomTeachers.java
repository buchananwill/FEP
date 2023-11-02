package com.futuredyme.Sandbox;


import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Relationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.Relationships.PartyRoleRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.PartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderRoleType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserRoleType;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Data.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.*;
import java.util.stream.Collectors;


import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntitySource;
import static com.futuredyme.Sandbox.SubjectName.*;

public class RandomTeachers {

    public static void init(Session session, CoursePresets coursePresets) {

        List<DepartmentDTO> juddPresetDepartments = RandomTeachers.getJuddPresetDepartments(coursePresets);
        PartyGroup juddFaculty = new PartyGroup().setPartyGroupType(DIVISION).setName(FACULTY_GROUP_NAME);




            juddPresetDepartments.forEach(departmentDTO -> {
                persistEntitySource(session, departmentDTO.getEmploymentRelationships());
                persistEntitySource(session, departmentDTO.getTeachers());
                persistEntitySource(session, departmentDTO.getPartyRoles());
                session.persist(departmentDTO.getDepartment());
            });
            session.persist(juddFaculty);



    }

    private static final RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

    private static final Map<SubjectName, Integer> TEACHER_NUMBERS_1 = Map.of(
            ART, 2,
            BIOLOGY, 8,
            CHEMISTRY, 7,
            CLASSICAL_CIV, 2,
            COMPUTING, 2,
            DESIGN_AND_T, 4,
            ECONOMICS, 3,
            ENGLISH, 10,
            FORM_PERIOD, 0,
            FRENCH, 3);

    private static final Map<SubjectName, Integer> TEACHER_NUMBERS_2 = Map.of(
            FURTHER_MATHS_1, 0,
            FURTHER_MATHS_2, 0,
            GAMES, 0,
            GEOGRAPHY, 5,
            GERMAN, 6,
            GP, 0,
            HISTORY, 5,
            LATIN, 2,
            LEARNING_DEVELOPMENT, 0,
            MATHS, 15);

    private static final Map<SubjectName, Integer> TEACHER_NUMBERS_3 = Map.of(
            MUSIC, 3,
            PE, 8,
            PHILOSOPHY, 2,
            PHYSICS, 6,
            RS, 5,
            REGISTRATION, 0
            );

    public static final String ORGANISATION_DIVISION_GROUP_TYPE_NAME = "Division";
    public static final String EMPLOYMENT = "Employment";
    public static final String FACULTY_GROUP_NAME = "Faculty";
    public static final String DEPARTMENT_TYPE_NAME = "Department";
    public static final String TEACHER_ROLE_TYPE_NAME = "Teacher";
    private static final PartyGroupType DIVISION = new PartyGroupType(ORGANISATION_DIVISION_GROUP_TYPE_NAME);
    private static final PartyGroupType DEPARTMENT = new PartyGroupType(DEPARTMENT_TYPE_NAME);
    private static final ProviderRoleType SUBJECT_DEPARTMENT = new ProviderRoleType("Service Provider " + DEPARTMENT_TYPE_NAME);
    private static final ProviderRoleType DEPARTMENT_EMPLOYER = new ProviderRoleType("Employment Provider " + DEPARTMENT_TYPE_NAME);
    private static final ProviderRoleType TEACHER = new ProviderRoleType(TEACHER_ROLE_TYPE_NAME);
    private static final PartyRoleRelationshipType EMPLOYMENT_RELATIONSHIP_TYPE = new PartyRoleRelationshipType(EMPLOYMENT);

    public RandomTeachers() {
    }

    private DepartmentDTO getRandomTeachers(int howMany, ServiceProductCategory serviceProductCategory) {
        PartyGroup department = new PartyGroup()
                .setPartyGroupType(RandomTeachers.DEPARTMENT)
                .setName(serviceProductCategory.getName() + " " + DEPARTMENT_TYPE_NAME);

        DepartmentDTO responseObject = new DepartmentDTO(department);


        // Set up the Service ProviderRoleType for this subject department.
        ProviderRoleType providerRoleType = new ProviderRoleType();
        providerRoleType.setParentType(TEACHER);
        providerRoleType.setServiceProviderCategory(serviceProductCategory);
        providerRoleType.setName(serviceProductCategory.getName() + " " + TEACHER_ROLE_TYPE_NAME);

        // Set up the department itself, with user and provider roles.
        PartyRole departmentEmployer = new PartyRole()
                .setPartyRoleType(DEPARTMENT_EMPLOYER)
                .setPartyAssignedToRole(department)
                .setRoleName(serviceProductCategory.getName() + " " + DEPARTMENT_TYPE_NAME + " as Employer");

        PartyRole departmentProvider = new PartyRole()
                .setRoleName(serviceProductCategory.getName() + " " + DEPARTMENT_TYPE_NAME + " as Teaching Provider")
                .setPartyRoleType(SUBJECT_DEPARTMENT)
                .setPartyAssignedToRole(department);


        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);
        department.getMembersOfGroup().addAll(people);

        responseObject.getTeachers().addAll(people);

        List<PartyRole> list = people.stream().map(person -> new PartyRole().setPartyRoleType(providerRoleType).setPartyAssignedToRole(person)).toList();

        List<PartyRoleRelationship> principleEmployerRelationships = list.stream().map(partyRoleInstance -> new PartyRoleRelationship("Principle employer")
                .setPartyRoleRelationshipType(EMPLOYMENT_RELATIONSHIP_TYPE)
                .setFromPartyRole(departmentEmployer)
                .setToPartyRole(partyRoleInstance)
        ).toList();

        responseObject.getEmploymentRelationships().addAll(principleEmployerRelationships);


        List<PartyRole> partyRoles = responseObject.getPartyRoles();
        partyRoles.add(departmentEmployer);
        partyRoles.add(departmentProvider);
        partyRoles.addAll(list);


        return responseObject;
    }

    public static List<DepartmentDTO> getJuddPresetDepartments(CoursePresets coursePresets) {
        Map<SubjectName, Integer> allTeachers = new HashMap<>(TEACHER_NUMBERS_1);
        allTeachers.putAll(TEACHER_NUMBERS_2);
        allTeachers.putAll(TEACHER_NUMBERS_3);

        RandomTeachers randomTeachers = new RandomTeachers();
        SUBJECT_DEPARTMENT.setPersonCanPerformRole(false);
        ServiceProductCategory secondarySchoolTeaching = coursePresets.getSecondarySchoolTeaching();
        TEACHER.setServiceProviderCategory(secondarySchoolTeaching);


        List<DepartmentDTO> responseList = new ArrayList<>();
        Set<ServiceProductCategory> uniqueValues = new HashSet<>();
        for (ServiceProductCycleSchema serviceProductCycleSchema : coursePresets.getAllCourses()) {
            ServiceProductType serviceProductType = serviceProductCycleSchema.getServiceProductType();
            ServiceProductCategory subject = serviceProductType.getProductBasis();
            if (uniqueValues.add(subject)) {
                Integer integer = allTeachers.get(valueOf(subject.getName()));
                integer = integer == null ? 0 : integer;
                DepartmentDTO teachers = randomTeachers.getRandomTeachers(integer, subject);
                responseList.add(teachers);
            }
        }
        return responseList;

    }

}
