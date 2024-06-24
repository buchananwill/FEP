package com.futuredyme.Sandbox.JuddGenerators;


import com.futuredyme.Sandbox.GeneratorsV2.PersonGenerator;
import com.futuredyme.Scheduling.Build.Jank.CourseCache;
import com.futuredyme.Entities.Party.Person.PersonNameJoin;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationship;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.futuredyme.ServiceLayers.Hibernate.Create.persistEntityList;


@Component
@Profile("init-judd")
public class JuddTeachersGenerator {

    private final SessionFactory sessionFactory;
    private OrganizationType division;
    private OrganizationType department;
    private ProviderRoleType teacher;
    private ProviderRoleType faculty;
    private final PersonGenerator personGenerator;

    public void run() {

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            teacher = Find.findUniquelyNamedEntityByName(session, PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME, ProviderRoleType.class);
            faculty = Find.findUniquelyNamedEntityByName(session, PartyAndRoleTypes.FACULTY_GROUP_NAME, ProviderRoleType.class);

            List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = session.createSelectionQuery("from WorkProjectSeriesSchema ", WorkProjectSeriesSchema.class).getResultList();
            CourseCache courseCache = new JuddCourseCacheFromDatabase(workProjectSeriesSchemaList);
            division = Find.findUniquelyNamedEntityByName(session, PartyAndRoleTypes.ORGANISATION_DIVISION_GROUP_TYPE_NAME, OrganizationType.class);
            department = Find.findUniquelyNamedEntityByName(session, PartyAndRoleTypes.DEPARTMENT_TYPE_NAME, OrganizationType.class);

            List<DepartmentInitContainer> juddPresetDepartments = this.getJuddPresetDepartments(courseCache, session);
            Organization juddFaculty = new Organization(PartyAndRoleTypes.FACULTY_GROUP_NAME, this.division);


            juddPresetDepartments.forEach(departmentInitContainer -> {

//                persistEntityList(session, departmentInitContainer.getTeachers().stream().map(Person::getPersonNameJoins).flatMap(Collection::stream).map(PersonNameJoin::getPersonName).toList());
//                persistEntityList(session, departmentInitContainer.getTeachers());
                persistEntityList(session, departmentInitContainer.getEmploymentRelationships());
                session.persist(departmentInitContainer.getDepartment());
                persistEntityList(session, departmentInitContainer.getPartyRoles());
            });
            session.persist(juddFaculty);
            session.flush();
            transaction.commit();
        }


        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            List<ProviderRoleAvailability> availabilities = new ArrayList<>();
            List<ProviderRole> fromProviderRolePr = session.createSelectionQuery("from ProviderRole pr", ProviderRole.class).getResultList();
            List<CycleSubspan> cycleSubspanList = Find.findAllCycleSubspans(session, 1L);
            for (ProviderRole providerRole : fromProviderRolePr) {
                for (CycleSubspan cycleSubspan : cycleSubspanList) {
                    ProviderRoleAvailability providerRoleAvailability = new ProviderRoleAvailability(providerRole, cycleSubspan, AvailabilityCode.TRUE);
                    availabilities.add(providerRoleAvailability);
                }
            }
            availabilities.forEach(session::persist);
            session.flush();
            transaction.commit();
        }


    }

    private static final RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

    private static final Map<String, Integer> TEACHER_NUMBERS_1 = Map.of(
            AcademicConstants.ART, 2,
            AcademicConstants.BIOLOGY, 8,
            AcademicConstants.CHEMISTRY, 7,
            AcademicConstants.CLASSICAL_CIV, 2,
            AcademicConstants.COMPUTING, 3,
            AcademicConstants.DESIGN_AND_T, 4,
            AcademicConstants.ECONOMICS, 3,
            AcademicConstants.ENGLISH, 10,
            AcademicConstants.FORM_PERIOD, 0,
            AcademicConstants.FRENCH, 3);

    private static final Map<String, Integer> TEACHER_NUMBERS_2 = Map.of(
            AcademicConstants.FURTHER_MATHS_1, 0,
            AcademicConstants.FURTHER_MATHS_2, 0,
            AcademicConstants.GAMES, 0,
            AcademicConstants.GEOGRAPHY, 5,
            AcademicConstants.GERMAN, 6,
            AcademicConstants.GP, 2,
            AcademicConstants.HISTORY, 5,
            AcademicConstants.LATIN, 2,
            AcademicConstants.LEARNING_DEVELOPMENT, 0,
            AcademicConstants.MATHS, 15);

    private static final Map<String, Integer> TEACHER_NUMBERS_3 = Map.of(
            AcademicConstants.MUSIC, 3,
            AcademicConstants.PE, 8,
            AcademicConstants.PHILOSOPHY, 2,
            AcademicConstants.PHYSICS, 6,
            AcademicConstants.RS, 5,
            AcademicConstants.REGISTRATION, 0
    );

    public JuddTeachersGenerator(SessionFactory sessionFactory, PersonGenerator personGenerator) {
        this.sessionFactory = sessionFactory;

        this.personGenerator = personGenerator;
    }

    private DepartmentInitContainer getRandomTeachers(int howMany, KnowledgeDomain knowledgeDomain, Set<WorkTaskType> workTaskTypeSet) {
        Organization department = new Organization(knowledgeDomain.getName() + " " + PartyAndRoleTypes.DEPARTMENT_TYPE_NAME, this.department);


        DepartmentInitContainer responseObject = new DepartmentInitContainer(department);

        ProviderRole departmentTeachingProvider = new ProviderRole(knowledgeDomain, department);
        departmentTeachingProvider.setName(knowledgeDomain.getName() + " " + PartyAndRoleTypes.DEPARTMENT_TYPE_NAME + " as Teaching Provider");
        departmentTeachingProvider.setType(faculty);
        UserRole departmentEmployer = new UserRole(knowledgeDomain.getServiceCategory(), department);
        departmentEmployer.setName(department.getName() + " as employer");

        List<Person> people = Stream.generate(personGenerator).limit(howMany).toList();

//        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);
//        people.forEach(p -> p.attachToParent(department)); No longer valid without encapsulating in a PartyNode
//        department.getMembersOfGroup().addAll(people);
        responseObject.getTeachers().addAll(people);
            List<ProviderRole> providerRoleList = people.stream().map(person -> {
                        ProviderRole providerRole = new ProviderRole(knowledgeDomain, person);
                                providerRole.setName(PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME);
                                providerRole.setType(teacher);
                                return providerRole;
                    })
                .toList();

        for (WorkTaskType workTaskType : workTaskTypeSet) {

            // Set up the department as, with provider roles for teaching and employing.
            List<PartyRoleRelationship> principleEmployerRelationships = providerRoleList.stream()
                    .map(partyRoleInstance -> new PartyRoleRelationship(
                                    workTaskType,
                                    partyRoleInstance,
                                    departmentEmployer
                            )
                    ).toList();
            // Designate every teacher in this department as suitable for every task type.
            providerRoleList.stream().map(ProviderRole::getParty).forEach(party -> {
                Set<ProviderRoleTypeWorkTaskTypeSuitability> workTaskTypeSuitabilities = party.getWorkTaskTypeProviderRoleTypeSuitabilities();
                ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability = new ProviderRoleTypeWorkTaskTypeSuitability(party, teacher, workTaskType);
                providerRoleTypeWorkTaskTypeSuitability.setRating(4F); // Set the rating to max initially for every teacher in this department.
                workTaskTypeSuitabilities.add(providerRoleTypeWorkTaskTypeSuitability);
                    }
            );

            responseObject.getEmploymentRelationships().addAll(principleEmployerRelationships);
            List<ProviderRole> partyRoles = responseObject.getPartyRoles();
            partyRoles.add(departmentTeachingProvider);
            partyRoles.addAll(providerRoleList);
        }



        return responseObject;
    }

    private List<DepartmentInitContainer> getJuddPresetDepartments(CourseCache courseCache, Session session) {
        Map<String, Integer> allTeachers = new HashMap<>(TEACHER_NUMBERS_1);
        allTeachers.putAll(TEACHER_NUMBERS_2);
        allTeachers.putAll(TEACHER_NUMBERS_3);

        Set<WorkProjectSeriesSchema> allCourses = courseCache.getAllCourses();

        Map<KnowledgeDomain, List<WorkProjectSeriesSchema>> knowledgeDomainListMap = allCourses.stream().collect(Collectors.groupingBy(serviceProductSeriesSchema -> serviceProductSeriesSchema.getWorkTaskType().getKnowledgeDomain()));

        Map<List<WorkProjectSeriesSchema>, Set<WorkTaskType>> listSetMap = knowledgeDomainListMap.values().stream().collect(Collectors.toMap(
                list -> list,
                list -> list.stream().map(WorkProjectSeriesSchema::getWorkTaskType).collect(Collectors.toSet())
        ));
        List<DepartmentInitContainer> responseList = new ArrayList<>();



        knowledgeDomainListMap.keySet().stream().filter(knowledgeDomain -> allTeachers.get(knowledgeDomain.getName()) !=null && allTeachers.get(knowledgeDomain.getName()) > 0).map(domain -> getRandomTeachers(allTeachers.get(domain.getName()), domain, listSetMap.get(knowledgeDomainListMap.get(domain)))).forEach(responseList::add);

        return responseList;

    }

}
