package com.futuredyme.Sandbox.CycleWorkshopGenerators;


import com.futuredyme.DomainData.EducationScheduling.School.CourseCache;
import com.futuredyme.GenericData.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.GenericData.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.JuddGenerators.DepartmentInitContainer;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.GenericData.PhysicalEntities.TestPersistence.persistEntityList;


@Component
public class RmMechanicGenerator {

    private final SessionFactory sessionFactory;
    private PartyGroupType division;
    private PartyGroupType department;

    public void run() {

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            List<ServiceProductSeriesSchema> serviceProductSeriesSchemaList = session.createSelectionQuery("from ServiceProductSeriesSchema ", ServiceProductSeriesSchema.class).getResultList();
            CourseCache courseCache = new JuddCourseCacheFromDatabase(serviceProductSeriesSchemaList);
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

    public RmMechanicGenerator(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;

    }

    private DepartmentInitContainer getRandomMechanics(int howMany, KnowledgeDomain knowledgeDomain, Set<ServiceProductType> serviceProductTypeSet) {
        PartyGroup department = new PartyGroup()
                .setPartyGroupType(this.department)
                .setName(knowledgeDomain.getName() + " " + PartyTypes.DEPARTMENT_TYPE_NAME);

        DepartmentInitContainer responseObject = new DepartmentInitContainer(department);

        ProviderPartyRole departmentTeachingProvider = new ProviderPartyRole(knowledgeDomain, department).setName(knowledgeDomain.getName() + " " + PartyTypes.DEPARTMENT_TYPE_NAME + " as Teaching Provider");
            UserPartyRole departmentEmployer = new UserPartyRole(knowledgeDomain.getServiceCategory(), department)
                    .setName(department.getName() + " as employer");

        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);
        department.getMembersOfGroup().addAll(people);
        responseObject.getTeachers().addAll(people);
            List<ProviderPartyRole> providerPartyRoleList = people.stream().map(person -> new ProviderPartyRole(knowledgeDomain, person)
                .setName(PartyTypes.TEACHER_PROVIDER_ROLE_NAME))
                .toList();

        for (ServiceProductType serviceProductType : serviceProductTypeSet) {

        // Set up the department as, with provider roles for teaching and employing.
        List<PartyRoleRelationship> principleEmployerRelationships = providerPartyRoleList.stream()
                .map(partyRoleInstance -> new PartyRoleRelationship(
                                serviceProductType,
                                partyRoleInstance,
                                departmentEmployer
                        )
                ).toList();

        providerPartyRoleList.forEach(providerPartyRole -> providerPartyRole.getServiceCompetencies().add(
                new ServiceCompetency(providerPartyRole, serviceProductType.getKnowledgeLevel() )
        ));

        responseObject.getEmploymentRelationships().addAll(principleEmployerRelationships);
        List<ProviderPartyRole> partyRoles = responseObject.getPartyRoles();
        partyRoles.add(departmentTeachingProvider);
        partyRoles.addAll(providerPartyRoleList);
        }



        return responseObject;
    }

    private List<DepartmentInitContainer> getJuddPresetDepartments(CourseCache courseCache, Session session) {
        Map<String, Integer> allTeachers = new HashMap<>(TEACHER_NUMBERS_1);
        allTeachers.putAll(TEACHER_NUMBERS_2);
        allTeachers.putAll(TEACHER_NUMBERS_3);

        Set<ServiceProductSeriesSchema> allCourses = courseCache.getAllCourses();

        Map<KnowledgeDomain, List<ServiceProductSeriesSchema>> knowledgeDomainListMap = allCourses.stream().collect(Collectors.groupingBy(serviceProductCycleSchema -> serviceProductCycleSchema.getServiceProductType().getKnowledgeDomain()));

        Map<List<ServiceProductSeriesSchema>, Set<ServiceProductType>> listSetMap = knowledgeDomainListMap.values().stream().collect(Collectors.toMap(
                list -> list,
                list -> list.stream().map(ServiceProductSeriesSchema::getServiceProductType).collect(Collectors.toSet())
        ));
        List<DepartmentInitContainer> responseList = new ArrayList<>();

        knowledgeDomainListMap.keySet().stream().filter(knowledgeDomain -> allTeachers.get(knowledgeDomain.getName()) !=null && allTeachers.get(knowledgeDomain.getName()) > 0).map(domain -> getRandomMechanics(allTeachers.get(domain.getName()), domain, listSetMap.get(knowledgeDomainListMap.get(domain)))).forEach(responseList::add);

        return responseList;

    }

}
