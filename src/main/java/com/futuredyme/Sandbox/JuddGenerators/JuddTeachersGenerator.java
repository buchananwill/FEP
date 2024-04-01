package com.futuredyme.Sandbox.JuddGenerators;


import com.futuredyme.Data.Domain.EducationScheduling.BuildManager.CourseCache;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Roles.AvailabilityCode;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Data.Generic.Roles.Party.ProviderRoleAvailability;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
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

import static com.futuredyme.ServiceLayers.Hibernate.Create.persistEntityList;


@Component
@Profile("init-judd")
public class JuddTeachersGenerator {

    private final SessionFactory sessionFactory;
    private OrganizationType division;
    private OrganizationType department;
    private ProviderRoleType teacher;
    private ProviderRoleType faculty;

    public void run() {

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            teacher = new ProviderRoleType(PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME);
            session.persist(teacher);

            faculty = new ProviderRoleType(PartyAndRoleTypes.FACULTY_GROUP_NAME);
            session.persist(faculty);

            List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = session.createSelectionQuery("from WorkProjectSeriesSchema ", WorkProjectSeriesSchema.class).getResultList();
            CourseCache courseCache = new JuddCourseCacheFromDatabase(workProjectSeriesSchemaList);
            division = Find.findUniquelyNamedEntityByName(session, PartyAndRoleTypes.ORGANISATION_DIVISION_GROUP_TYPE_NAME, OrganizationType.class);
            department = Find.findUniquelyNamedEntityByName(session, PartyAndRoleTypes.DEPARTMENT_TYPE_NAME, OrganizationType.class);

            List<DepartmentInitContainer> juddPresetDepartments = this.getJuddPresetDepartments(courseCache, session);
            Organization juddFaculty = new Organization(PartyAndRoleTypes.FACULTY_GROUP_NAME, this.division);

            juddPresetDepartments.forEach(departmentInitContainer -> {
                persistEntityList(session, departmentInitContainer.getTeachers());
                persistEntityList(session, departmentInitContainer.getEmploymentRelationships());
                persistEntityList(session, departmentInitContainer.getPartyRoles());
                session.persist(departmentInitContainer.getDepartment());
            });
            session.persist(juddFaculty);
            session.flush();
            transaction.commit();
        }

        // Legacy code generating the suitability rating cross-product.
//        try (Session session = sessionFactory.openSession()) {
//            Transaction transaction = session.beginTransaction();
//
//            List<ProviderRoleTypeWorkTaskTypeSuitability> competencies = new ArrayList<>();
//            List<WorkTaskType> allWorkTaskTypes = Find.findAllWorkTaskTypes(session);
//            List<ProviderRole> fromProviderRolePr = session.createSelectionQuery("from ProviderRole pr", ProviderRole.class).getResultList();
//            for (ProviderRole providerRole : fromProviderRolePr) {
//                Party party = providerRole.getParty();
//                Set<WorkTaskType> workTaskTypes = new HashSet<>(party.getWorkTaskTypeProviderRoleTypeSuitabilities().stream().map(ProviderRoleTypeWorkTaskTypeSuitability::getWorkTaskType).toList());
//                for (WorkTaskType workTaskType : allWorkTaskTypes) {
//                    if (!workTaskTypes.contains(workTaskType)) {
//                        ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability = new ProviderRoleTypeWorkTaskTypeSuitability(party, teacher, workTaskType);
//                        providerRoleTypeWorkTaskTypeSuitability.setRating(0F);
//                        competencies.add(providerRoleTypeWorkTaskTypeSuitability);
//                    }
//                }
//            }
//            competencies.forEach(session::persist);
//            session.flush();
//            transaction.commit();
//        }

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

    public JuddTeachersGenerator(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;

    }

    private DepartmentInitContainer getRandomTeachers(int howMany, KnowledgeDomain knowledgeDomain, Set<WorkTaskType> workTaskTypeSet) {
        Organization department = new Organization(knowledgeDomain.getName() + " " + PartyAndRoleTypes.DEPARTMENT_TYPE_NAME, this.department);


        DepartmentInitContainer responseObject = new DepartmentInitContainer(department);

        ProviderRole departmentTeachingProvider = new ProviderRole(knowledgeDomain, department);
        departmentTeachingProvider.setName(knowledgeDomain.getName() + " " + PartyAndRoleTypes.DEPARTMENT_TYPE_NAME + " as Teaching Provider");
        departmentTeachingProvider.setProviderRoleType(faculty);
        UserRole departmentEmployer = new UserRole(knowledgeDomain.getServiceCategory(), department);
        departmentEmployer.setName(department.getName() + " as employer");

        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);
//        people.forEach(p -> p.attachToParent(department)); No longer valid without encapsulating in a PartyNode
//        department.getMembersOfGroup().addAll(people);
        responseObject.getTeachers().addAll(people);
            List<ProviderRole> providerRoleList = people.stream().map(person -> {
                        ProviderRole providerRole = new ProviderRole(knowledgeDomain, person);
                                providerRole.setName(PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME);
                                providerRole.setProviderRoleType(teacher);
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
