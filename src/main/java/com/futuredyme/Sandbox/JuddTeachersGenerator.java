package com.futuredyme.Sandbox;


import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.REST.AcademicScheduling.Services.AcademicDataService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.*;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntityList;
import static com.futuredyme.Sandbox.CoreTypes.*;
import static com.futuredyme.Sandbox.SubjectName.*;

public class JuddTeachersGenerator {

    private final PartyGroupType division;
    private final PartyGroupType department;
    private final ServiceRoleType education;
    private final PartyRoleRelationshipType employmentRelationshipType;

    public static void main(String[] args) {
        SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory();
        try (Session session = updateSessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            CoursePresets coursePresets = new JuddCoursePresetsFromDatabase(session);
            JuddTeachersGenerator juddTeachersGenerator = new JuddTeachersGenerator(session);

            List<DepartmentInitContainer> juddPresetDepartments = juddTeachersGenerator.getJuddPresetDepartments(coursePresets);
            PartyGroup juddFaculty = new PartyGroup().setPartyGroupType(juddTeachersGenerator.division).setName(CoreTypes.FACULTY_GROUP_NAME);


            juddPresetDepartments.forEach(departmentInitContainer -> {
                persistEntityList(session, departmentInitContainer.getEmploymentRelationships());
                persistEntityList(session, departmentInitContainer.getTeachers());
                persistEntityList(session, departmentInitContainer.getPartyRoles());
                session.persist(departmentInitContainer.getDepartment());
            });
            session.persist(juddFaculty);
            session.flush();
            transaction.commit();
        } finally {
            updateSessionFactory.close();
        }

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

    public JuddTeachersGenerator(Session session) {
        employmentRelationshipType = AcademicDataService.getUniquelyNamedEntityByName(session, EMPLOYMENT_RELATIONSHIP_TYPE_NAME, PartyRoleRelationshipType.class);
        education = AcademicDataService.getUniquelyNamedEntityByName(session, EDUCATION_SERVICE_ROLE_TYPE, ServiceRoleType.class);
        division = AcademicDataService.getUniquelyNamedEntityByName(session, ORGANISATION_DIVISION_GROUP_TYPE_NAME, PartyGroupType.class);
        department = AcademicDataService.getUniquelyNamedEntityByName(session, DEPARTMENT_TYPE_NAME, PartyGroupType.class);
    }

    private DepartmentInitContainer getRandomTeachers(int howMany, ServiceProductCategory serviceProductCategory) {
        PartyGroup department = new PartyGroup()
                .setPartyGroupType(this.department)
                .setName(serviceProductCategory.getName() + " " + CoreTypes.DEPARTMENT_TYPE_NAME);

        DepartmentInitContainer responseObject = new DepartmentInitContainer(department);


        // Set up the Service ProviderRoleType for this subject department.
        ServiceRoleType serviceRoleType = new ServiceRoleType();
        serviceRoleType.setParentType(this.education);
        serviceRoleType.setServiceProductCategory(serviceProductCategory);
        serviceRoleType.setName(serviceProductCategory.getName() + " " + CoreTypes.EDUCATION_SERVICE_ROLE_TYPE);

        // Set up the department itself, with user and provider roles.
        ProviderPartyRole departmentProvider = new ProviderPartyRole()
                .setRoleName(serviceProductCategory.getName() + " " + CoreTypes.DEPARTMENT_TYPE_NAME + " as Teaching Provider")
                .setPartyRoleType(this.education)
                .setPartyAssignedToRole(department);


        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);
        department.getMembersOfGroup().addAll(people);

        responseObject.getTeachers().addAll(people);

        List<ProviderPartyRole> list = people.stream().map(person -> new ProviderPartyRole().setPartyRoleType(serviceRoleType).setPartyAssignedToRole(person).setRoleName(TEACHER_PROVIDER_ROLE_NAME)).toList();

        List<PartyRoleRelationship> principleEmployerRelationships = list.stream().map(partyRoleInstance -> new PartyRoleRelationship("Principle employer")
                .setPartyRoleRelationshipType(this.employmentRelationshipType)
                .setFromPartyRole(departmentProvider)
                .setToPartyRole(partyRoleInstance)
        ).toList();

        responseObject.getEmploymentRelationships().addAll(principleEmployerRelationships);

        List<ProviderPartyRole> partyRoles = responseObject.getPartyRoles();
        partyRoles.add(departmentProvider);
        partyRoles.addAll(list);

        return responseObject;
    }

    private List<DepartmentInitContainer> getJuddPresetDepartments(CoursePresets coursePresets) {
        Map<SubjectName, Integer> allTeachers = new HashMap<>(TEACHER_NUMBERS_1);
        allTeachers.putAll(TEACHER_NUMBERS_2);
        allTeachers.putAll(TEACHER_NUMBERS_3);

        List<DepartmentInitContainer> responseList = new ArrayList<>();
        Set<ServiceProductCategory> uniqueValues = new HashSet<>();
        for (ServiceProductCycleSchema serviceProductCycleSchema : coursePresets.getAllCourses()) {
            ServiceProductType serviceProductType = serviceProductCycleSchema.getServiceProductType();
            ServiceProductCategory subject = serviceProductType.getProductCategory();
            if (subject.getName().equalsIgnoreCase(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)) continue;
            if (uniqueValues.add(subject)) {
                Integer integer = allTeachers.get(valueOf(subject.getName()));
                integer = integer == null ? 0 : integer;
                DepartmentInitContainer teachers = this.getRandomTeachers(integer, subject);
                responseList.add(teachers);
            }
        }
        return responseList;

    }

}
