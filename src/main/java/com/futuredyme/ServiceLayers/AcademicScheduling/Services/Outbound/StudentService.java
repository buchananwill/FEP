package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.HibernateDatabaseAccess;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.StudentDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.YearGroupDTO;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.SelectionQuery;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.InitializeTypes.*;
import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;
import static com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery.addUserRoleEntityGraph;

@Service
public class StudentService {

    private final SessionFactory sessionFactory;

    public StudentService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public  List<StudentDTO> getStudents() {
        List<StudentDTO> studentDTOList = new ArrayList<>();
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            List<UserPartyRole> studentRoles = HibernateQuery.getStudentRoles(session);
            List<StudentDTO> list = getStudentDTOs(studentRoles, session);
            studentDTOList.addAll(list);
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        }
        return studentDTOList;
    }

    @NotNull
    public static List<StudentDTO> getStudentDTOs(List<UserPartyRole> studentRoles, Session session) {
        Map<Integer, Integer> roleIdPartyIdMap = studentRoles.stream().collect(Collectors.toMap(
                UserPartyRole::getId,
                role -> role.getPartyAssignedToRole().getId()
        ));
        Map<Integer, String> userRoleIdToNameMap = HibernateQuery.getRoleIdToNameMap(session, roleIdPartyIdMap);
        return studentRoles.stream().map(studentRole ->
                StudentDTO.extractFromUserRoleAndName(studentRole, userRoleIdToNameMap.get(studentRole.getId()))).toList();
    }


    public List<YearGroupDTO> getYearGroupDTOs(List<Integer> yearGroupRankList) {
        List<PartyGroup> fromYearGroup;
        fromYearGroup = getYearGroups(yearGroupRankList);

        return fromYearGroup.stream().map(StudentService::convertYearGroupToDTO).toList();
    }

    public List<PartyGroup> getYearGroups(List<Integer> yearGroups) {

        try (Session session = sessionFactory.openSession()) {
            if (yearGroups == null || yearGroups.isEmpty()) {
                return getAllYearGroups(session);
            } else {
                return getYearGroupsOfRanks(session, yearGroups);
            }
        }

    }

    public List<PartyGroup> getAllYearGroups(Session session) {
        List<PartyGroup> resultList = session.createSelectionQuery("from PartyGroup pg " +
                        "join PartyGroupType pgt on pg.partyGroupType = pgt " +
                        "where pgt.name = :pgtName", PartyGroup.class)
                .setParameter("pgtName", PartyTypes.YEAR_GROUP_COHORT_TYPE_NAME)
                .getResultList();

        resultList.forEach(partyGroup -> Hibernate.initialize(partyGroup.getMembersOfGroup()));
        return resultList;
    }

    public static List<PartyGroup> getYearGroupsOfRanks(Session session, List<Integer> yearGroups) {
        List<PartyGroup> resultList = session.createSelectionQuery(" from PartyGroup yg ", PartyGroup.class)
                .getResultList();

            return     resultList.stream().filter(partyGroup -> yearGroups.contains(getYearGroupInt(partyGroup)))
                .toList();
    }

    private static YearGroupDTO convertYearGroupToDTO(PartyGroup yearGroup) {
        String name = yearGroup.getName();
        int yearGroupInt = getYearGroupInt(yearGroup);

        List<StudentDTO> studentDTOList = getStudentDTOList(yearGroup, yearGroupInt);
        return new YearGroupDTO(name, studentDTOList);
    }

    @NotNull
    private static List<StudentDTO> getStudentDTOList(PartyGroup yearGroup, int yearGroupInt) {
        return yearGroup.getMembersOfGroup().stream().filter(party -> party.getClass().equals(Person.class)).map(party -> (Person) party).map(person -> StudentDTO.extractFromPerson(person, yearGroupInt)).toList();
    }

    public static List<StudentDTO> getStudentsByPartyID(List<Integer> partyIDlist) {
        List<StudentDTO> studentDTOList = new ArrayList<>();

        try (SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory()) {
            updateSessionFactory.inTransaction(session -> {
                List<Person> responsePersonList = session.createSelectionQuery("select p " +
                                "from Person p " +
                                "where p.id IN :partyIDlist", Person.class)
                        .setParameter("partyIDlist", partyIDlist)
                        .getResultList()
                        .stream().toList();


                List<PartyRelationship> yearGroupMembership = session.createSelectionQuery("from PartyRelationship pr " +
                                "where pr.name = :yearGroupMembership", PartyRelationship.class)
                        .setParameter("yearGroupMembership", PartyTypes.YEAR_GROUP_MEMBERSHIP_TYPE_NAME)
                        .getResultList();

                List<PartyGroup> yearGroupCohortList = session.createSelectionQuery("from PartyGroup pg " +
                                "where pg.partyGroupType.name like :entryYear", PartyGroup.class)
                        .setParameter("entryYear", "%" + PartyTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + "%")
                        .getResultList();

                responsePersonList.forEach(person ->
                {
                    Integer party_id = person.getId();
                    Optional<Party> partyOptional = yearGroupMembership.stream().filter(findYearGroupMembership -> findYearGroupMembership.getToParty().getId().equals(party_id)).map(PartyRelationship::getFromParty).findFirst();
                    int yearGroupInt = 0;
//                                = getYearGroupInt(yearGroup);
                    if (partyOptional.isPresent()) {
                        try {
                            Party party = partyOptional.get();
                            if (party instanceof PartyGroup yearGroupCohort) {
                                String name = yearGroupCohort.getName();
                                String entryYear = name.substring(name.lastIndexOf(" "));
                                int entryYearInt = Integer.parseInt(entryYear);
                                yearGroupInt = convertEntryYearToYearGroupInt(entryYearInt);
                            }
                        } catch (Exception e) {
                            System.out.println(e.getMessage() + " - using default Year Group Value: 0");
                        }
                    }

                    StudentDTO studentDTO = StudentDTO.extractFromPerson(person, yearGroupInt);
                    studentDTOList.add(studentDTO);
                });
                session.close();
            });
        }
        return studentDTOList;
    }


    public static List<UserPartyRole> getSingleYearGroup(Session session, Integer yearGroupRankInt) {
        ServiceCategory serviceCategory = session.createSelectionQuery("from ServiceCategory sc " +
                        "join fetch ServiceCategoryType sct on sct = sc.serviceCategoryType " +
                        "where sct.name = :academicYear " +
                        "and sc.name like :yearGroupStr", ServiceCategory.class)
                .setParameter("academicYear", AcademicTypes.ACADEMIC_YEAR_NAME)
                .setParameter("yearGroupStr", "%" + yearGroupRankInt + "%")
                .uniqueResult();

        Set<ServiceProductType> serviceProductType = session.createSelectionQuery("from ServiceProductType spt " +
                        "where spt.serviceCategory = :serviceCat", ServiceProductType.class)
                .setParameter("serviceCat", serviceCategory)
                .getResultList().stream().collect(Collectors.toSet());



        SelectionQuery<UserPartyRole> userPartyRoles = session.createSelectionQuery("from UserPartyRole upr " +
                        "where upr.userRoleType.serviceProductType in :serviceProductTypeSet ", UserPartyRole.class)
                .setParameter("serviceProductTypeSet", serviceProductType);


        return addUserRoleEntityGraph(userPartyRoles, session).getResultList();
    }
    public static int convertEntryYearToYearGroupInt(int entryYearInt) {
        int yearGroupInt;
        yearGroupInt = LocalDate.now().getYear() - entryYearInt + ENTRY_YEAR_AT_SECONDARY_UK;
        return yearGroupInt;
    }

    public static int convertYearGroupIntToEntryYear(Integer yearGroupRankInt) {
        return LocalDate.now().getYear() - yearGroupRankInt + ENTRY_YEAR_AT_SECONDARY_UK;
    }

    public Person getPerson() {
        List<Person> list = new ArrayList<>();
        this.sessionFactory.inTransaction(session -> {

            list.addAll(session.createSelectionQuery("from Person ", Person.class)
                    .getResultList());


        });
        if (list.isEmpty()) return new Person();
        else return list.get(0);
    }

    @NotNull
    public static Function<Party, Person> convertPartyToPersonOrNull() {
        return party -> {
            if (party instanceof Person person) return person;
            else return null;
        };
    }
}
