package com.futuredyme.Sandbox;


import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderRoleType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserRoleType;

import java.util.*;
import java.util.stream.Collectors;


import static com.futuredyme.Sandbox.SubjectName.*;

public class RandomTeachers {

    public static void main(String[] args) {
        Map<SubjectName, Integer> allTeachers = new HashMap<>(TEACHER_NUMBERS_1);
        allTeachers.putAll(TEACHER_NUMBERS_2);
        allTeachers.putAll(TEACHER_NUMBERS_3);

        Integer total = allTeachers.values().stream().reduce(Integer::sum).orElse(0);

        allTeachers.entrySet().stream().collect(Collectors.toMap(
                entry -> entry.getKey().toString(),
                entry -> Utils.generatePersons(entry.getValue(), randomNameGenerator)
        ));


        System.out.println("Number of teachers at Judd: " + total);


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

    private static final String ORGANISATION_DIVISION_GROUP_TYPE_NAME = "Division";
    public static final PartyGroupType DIVISION = new PartyGroupType(ORGANISATION_DIVISION_GROUP_TYPE_NAME);
    public static final String FACULTY_GROUP_NAME = "Faculty";
    private static final String DEPARTMENT_TYPE_NAME = "Department";
    private static final PartyGroupType DEPARTMENT = new PartyGroupType(DEPARTMENT_TYPE_NAME);
    private static final ProviderRoleType SUBJECT_DEPARTMENT = new ProviderRoleType(DEPARTMENT_TYPE_NAME);
    private static final UserRoleType DEPARTMENT_EMPLOYER = new UserRoleType(DEPARTMENT_TYPE_NAME);
    private static final String TEACHER_ROLE_TYPE_NAME = "Teacher";
    private static final ProviderRoleType TEACHER = new ProviderRoleType(TEACHER_ROLE_TYPE_NAME);

    public RandomTeachers(CoursePresets coursePresets) {
    }

    public List<PartyRoleInstance> getRandomTeachers(int howMany, ServiceProductCategory serviceProductCategory) {
        PartyGroup department = new PartyGroup()
                .setPartyGroupType(RandomTeachers.DEPARTMENT)
                .setName(serviceProductCategory.getName() + " " + DEPARTMENT_TYPE_NAME);


        // Set up the Service ProviderRoleType for this subject department.
        ProviderRoleType providerRoleType = new ProviderRoleType();
        providerRoleType.setParentType(TEACHER);
        providerRoleType.setServiceProviderCategory(serviceProductCategory);
        providerRoleType.setName(serviceProductCategory.getName() + " " + TEACHER_ROLE_TYPE_NAME);

        // Set up the department itself, with user and provider roles.
        PartyRoleInstance departmentEmployer = new PartyRoleInstance()
                .setPartyRoleType(DEPARTMENT_EMPLOYER)
                .setPartyAssignedToRole(department)
                .setRoleName(serviceProductCategory.getName() + " " + DEPARTMENT_TYPE_NAME + " Employer");

        PartyRoleInstance departmentProvider = new PartyRoleInstance()
                .setRoleName(serviceProductCategory.getName() + " " + DEPARTMENT_TYPE_NAME)
                .setPartyRoleType(SUBJECT_DEPARTMENT)
                .setPartyAssignedToRole(department);


        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);
        department.getMembersOfGroup().addAll(people);

        List<PartyRoleInstance> list = people.stream().map(person -> new PartyRoleInstance().setPartyRoleType(providerRoleType)).toList();


        ArrayList<PartyRoleInstance> partyRoleInstances = new ArrayList<>(list);
        partyRoleInstances.add(departmentEmployer);
        partyRoleInstances.add(departmentProvider);

        return partyRoleInstances;
    }

    public static List<PartyRoleInstance> getJuddPresetDepartments(CoursePresets coursePresets) {
        RandomTeachers randomTeachers = new RandomTeachers(coursePresets);
        SUBJECT_DEPARTMENT.setPersonCanPerformRole(false);
        ServiceProductCategory secondarySchoolTeaching = coursePresets.getSecondarySchoolTeaching();
        TEACHER.setServiceProviderCategory(secondarySchoolTeaching);



        return coursePresets.getAllCourses()
                .stream()
                .map(ServiceProductCycleSchema::getServiceProductType)
                .map(ServiceProductType::getProductBasis)
                .distinct()
                .map(subject -> randomTeachers.getRandomTeachers(coursePresets.getTeachersPerSubject(subject), subject))
                .flatMap(List::stream)
                .toList();

    }

}
