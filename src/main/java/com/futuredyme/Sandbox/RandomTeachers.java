package com.futuredyme.Sandbox;


import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import org.hibernate.Session;

import java.util.*;


import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntitySource;
import static com.futuredyme.Sandbox.SubjectName.*;

public class RandomTeachers {

    public static void init(Session session, CoursePresets coursePresets) {

        List<DepartmentInitContainer> juddPresetDepartments = RandomTeachers.getJuddPresetDepartments(coursePresets);
        PartyGroup juddFaculty = new PartyGroup().setPartyGroupType(CoreTypes.DIVISION).setName(CoreTypes.FACULTY_GROUP_NAME);




            juddPresetDepartments.forEach(departmentInitContainer -> {
                persistEntitySource(session, departmentInitContainer.getEmploymentRelationships());
                persistEntitySource(session, departmentInitContainer.getTeachers());
                persistEntitySource(session, departmentInitContainer.getPartyRoles());
                session.persist(departmentInitContainer.getDepartment());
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

    public RandomTeachers() {
    }

    private DepartmentInitContainer getRandomTeachers(int howMany, ServiceProductCategory serviceProductCategory) {
        PartyGroup department = new PartyGroup()
                .setPartyGroupType(CoreTypes.DEPARTMENT)
                .setName(serviceProductCategory.getName() + " " + CoreTypes.DEPARTMENT_TYPE_NAME);

        DepartmentInitContainer responseObject = new DepartmentInitContainer(department);


        // Set up the Service ProviderRoleType for this subject department.
        ServiceRoleType serviceRoleType = new ServiceRoleType();
        serviceRoleType.setParentType(CoreTypes.EDUCATION);
        serviceRoleType.setServiceProviderCategory(serviceProductCategory);
        serviceRoleType.setName(serviceProductCategory.getName() + " " + CoreTypes.EDUCATION_SERVICE_ROLE_TYPE);

        // Set up the department itself, with user and provider roles.
        ProviderPartyRole departmentEmployer = new ProviderPartyRole()
                .setPartyRoleType(CoreTypes.EMPLOYER)
                .setPartyAssignedToRole(department)
                .setRoleName(serviceProductCategory.getName() + " " + CoreTypes.DEPARTMENT_TYPE_NAME + " as Employer");

        ProviderPartyRole departmentProvider = new ProviderPartyRole()
                .setRoleName(serviceProductCategory.getName() + " " + CoreTypes.DEPARTMENT_TYPE_NAME + " as Teaching Provider")
                .setPartyRoleType(CoreTypes.EDUCATION)
                .setPartyAssignedToRole(department);


        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);
        department.getMembersOfGroup().addAll(people);

        responseObject.getTeachers().addAll(people);

        List<ProviderPartyRole> list = people.stream().map(person -> new ProviderPartyRole().setPartyRoleType(serviceRoleType).setPartyAssignedToRole(person)).toList();

        List<PartyRoleRelationship> principleEmployerRelationships = list.stream().map(partyRoleInstance -> new PartyRoleRelationship("Principle employer")
                .setPartyRoleRelationshipType(CoreTypes.EMPLOYMENT_RELATIONSHIP_TYPE)
                .setFromPartyRole(departmentEmployer)
                .setToPartyRole(partyRoleInstance)
        ).toList();

        responseObject.getEmploymentRelationships().addAll(principleEmployerRelationships);

        List<ProviderPartyRole> partyRoles = responseObject.getPartyRoles();
        partyRoles.add(departmentEmployer);
        partyRoles.add(departmentProvider);
        partyRoles.addAll(list);

        return responseObject;
    }

    public static List<DepartmentInitContainer> getJuddPresetDepartments(CoursePresets coursePresets) {
        Map<SubjectName, Integer> allTeachers = new HashMap<>(TEACHER_NUMBERS_1);
        allTeachers.putAll(TEACHER_NUMBERS_2);
        allTeachers.putAll(TEACHER_NUMBERS_3);

        RandomTeachers randomTeachers = new RandomTeachers();
        ServiceProductCategory secondarySchoolTeaching = coursePresets.getSecondarySchoolTeaching();
        CoreTypes.EDUCATION.setServiceProviderCategory(secondarySchoolTeaching);


        List<DepartmentInitContainer> responseList = new ArrayList<>();
        Set<ServiceProductCategory> uniqueValues = new HashSet<>();
        for (ServiceProductCycleSchema serviceProductCycleSchema : coursePresets.getAllCourses()) {
            ServiceProductType serviceProductType = serviceProductCycleSchema.getServiceProductType();
            ServiceProductCategory subject = serviceProductType.getProductBasis();
            if (uniqueValues.add(subject)) {
                Integer integer = allTeachers.get(valueOf(subject.getName()));
                integer = integer == null ? 0 : integer;
                DepartmentInitContainer teachers = randomTeachers.getRandomTeachers(integer, subject);
                responseList.add(teachers);
            }
        }
        return responseList;

    }

}
