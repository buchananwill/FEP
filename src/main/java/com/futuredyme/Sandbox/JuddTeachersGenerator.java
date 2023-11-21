package com.futuredyme.Sandbox;


import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntityList;


@Component
public class JuddTeachersGenerator {

    private final SessionFactory sessionFactory;
    private PartyGroupType division;
    private PartyGroupType department;

    public void run() {

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            List<ServiceProductCycleSchema> serviceProductCycleSchemaList = session.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).getResultList();
            CourseCache courseCache = new JuddCourseCacheFromDatabase(serviceProductCycleSchemaList);
            division = AcademicDataService.getUniquelyNamedEntityByName(session, PartyTypes.ORGANISATION_DIVISION_GROUP_TYPE_NAME, PartyGroupType.class);
            department = AcademicDataService.getUniquelyNamedEntityByName(session, PartyTypes.DEPARTMENT_TYPE_NAME, PartyGroupType.class);

            List<DepartmentInitContainer> juddPresetDepartments = this.getJuddPresetDepartments(courseCache, session);
            PartyGroup juddFaculty = new PartyGroup().setPartyGroupType(this.division).setName(PartyTypes.FACULTY_GROUP_NAME);

            juddPresetDepartments.forEach(departmentInitContainer -> {
                persistEntityList(session, departmentInitContainer.getEmploymentRelationships());
                persistEntityList(session, departmentInitContainer.getTeachers());
                persistEntityList(session, departmentInitContainer.getPartyRoles());
                session.persist(departmentInitContainer.getDepartment());
            });
            session.persist(juddFaculty);
            session.flush();
            transaction.commit();
        }

    }

    private static final RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

    private static final Map<String, Integer> TEACHER_NUMBERS_1 = Map.of(
            AcademicTypes.ART, 2,
            AcademicTypes.BIOLOGY, 8,
            AcademicTypes.CHEMISTRY, 7,
            AcademicTypes.CLASSICAL_CIV, 2,
            AcademicTypes.COMPUTING, 2,
            AcademicTypes.DESIGN_AND_T, 4,
            AcademicTypes.ECONOMICS, 3,
            AcademicTypes.ENGLISH, 10,
            AcademicTypes.FORM_PERIOD, 0,
            AcademicTypes.FRENCH, 3);

    private static final Map<String, Integer> TEACHER_NUMBERS_2 = Map.of(
            AcademicTypes.FURTHER_MATHS_1, 0,
            AcademicTypes.FURTHER_MATHS_2, 0,
            AcademicTypes.GAMES, 0,
            AcademicTypes.GEOGRAPHY, 5,
            AcademicTypes.GERMAN, 6,
            AcademicTypes.GP, 0,
            AcademicTypes.HISTORY, 5,
            AcademicTypes.LATIN, 2,
            AcademicTypes.LEARNING_DEVELOPMENT, 0,
            AcademicTypes.MATHS, 15);

    private static final Map<String, Integer> TEACHER_NUMBERS_3 = Map.of(
            AcademicTypes.MUSIC, 3,
            AcademicTypes.PE, 8,
            AcademicTypes.PHILOSOPHY, 2,
            AcademicTypes.PHYSICS, 6,
            AcademicTypes.RS, 5,
            AcademicTypes.REGISTRATION, 0
    );

    public JuddTeachersGenerator(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;

    }

    private DepartmentInitContainer getRandomTeachers(int howMany, KnowledgeDomain knowledgeDomain, Set<ServiceProductType> serviceProductTypeSet) {
        PartyGroup department = new PartyGroup()
                .setPartyGroupType(this.department)
                .setName(knowledgeDomain.getName() + " " + PartyTypes.DEPARTMENT_TYPE_NAME);

        DepartmentInitContainer responseObject = new DepartmentInitContainer(department);



        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);
        department.getMembersOfGroup().addAll(people);
        responseObject.getTeachers().addAll(people);

        for (ServiceProductType serviceProductType : serviceProductTypeSet) {
        ServiceRoleType levelSpecificSubjectTeachingRoleType = new ServiceRoleType.Builder(serviceProductType)
                .build();

        // Set up the department as, with provider roles for teaching and employing.
        ProviderPartyRole departmentTeachingProvider = new ProviderPartyRole()
                .setServiceRoleType(levelSpecificSubjectTeachingRoleType)
                .setName(serviceProductType.getName() + " " + PartyTypes.DEPARTMENT_TYPE_NAME + " as Teaching Provider")
                .setPartyAssignedToRole(department);

        UserPartyRole departmentEmployer = new UserPartyRole()
                .setServiceRoleType(levelSpecificSubjectTeachingRoleType)
                .setName(department.getName() + " as employer")
                .setPartyAssignedToRole(department);

        List<ProviderPartyRole> list = people.stream().map(person -> new ProviderPartyRole()
                .setServiceRoleType(levelSpecificSubjectTeachingRoleType)
                .setPartyAssignedToRole(person)
                .setName(PartyTypes.TEACHER_PROVIDER_ROLE_NAME))
                .toList();

        List<PartyRoleRelationship> principleEmployerRelationships = list.stream()
                .map(partyRoleInstance -> new PartyRoleRelationship(
                                serviceProductType,
                                partyRoleInstance,
                                departmentEmployer
                        )
                ).toList();

        responseObject.getEmploymentRelationships().addAll(principleEmployerRelationships);
        List<ProviderPartyRole> partyRoles = responseObject.getPartyRoles();
        partyRoles.add(departmentTeachingProvider);
        partyRoles.addAll(list);
        }



        return responseObject;
    }

    private List<DepartmentInitContainer> getJuddPresetDepartments(CourseCache courseCache, Session session) {
        Map<String, Integer> allTeachers = new HashMap<>(TEACHER_NUMBERS_1);
        allTeachers.putAll(TEACHER_NUMBERS_2);
        allTeachers.putAll(TEACHER_NUMBERS_3);

        Set<ServiceProductCycleSchema> allCourses = courseCache.getAllCourses();

        Map<KnowledgeDomain, List<ServiceProductCycleSchema>> knowledgeDomainListMap = allCourses.stream().collect(Collectors.groupingBy(serviceProductCycleSchema -> serviceProductCycleSchema.getServiceProductType().getKnowledgeDomain()));

        Map<List<ServiceProductCycleSchema>, Set<ServiceProductType>> listSetMap = knowledgeDomainListMap.values().stream().collect(Collectors.toMap(
                list -> list,
                list -> list.stream().map(ServiceProductCycleSchema::getServiceProductType).collect(Collectors.toSet())
        ));
        List<DepartmentInitContainer> responseList = new ArrayList<>();

        knowledgeDomainListMap.keySet().stream().filter(knowledgeDomain -> allTeachers.get(knowledgeDomain.getName()) !=null && allTeachers.get(knowledgeDomain.getName()) > 0).map(domain -> getRandomTeachers(allTeachers.get(domain.getName()), domain, listSetMap.get(knowledgeDomainListMap.get(domain)))).forEach(responseList::add);

        return responseList;

    }

}
