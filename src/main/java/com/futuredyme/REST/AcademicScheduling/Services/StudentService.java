package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.HibernateSupabaseAccess;
import com.futuredyme.REST.AcademicScheduling.DTO.StudentDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.YearGroupDTO;
import com.futuredyme.Sandbox.JuddCoursePresets;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

@Service
public class StudentService {

    private static final String YEAR_GROUP_TYPE_NAME = JuddCoursePresets.YEAR_GROUP_TYPE_NAME;

    public static List<StudentDTO> getStudents() {
        List<YearGroupDTO> yearGroupDTOS = getYearGroupDTOs(new ArrayList<>());
        return yearGroupDTOS.stream().flatMap(yearGroupDTO -> yearGroupDTO.getStudentList().stream()).sorted(getYearThenNameComparator()).limit(100).toList();
    }

    private static Comparator<StudentDTO> getYearThenNameComparator() {
        return Comparator.comparing(StudentDTO::yearGroup).thenComparing(StudentDTO::name);
    }


    public static List<YearGroupDTO> getYearGroupDTOs(List<Integer> yearGroupRankList) {
        List<PartyGroup> fromYearGroup;
        fromYearGroup = getYearGroups(yearGroupRankList);

        return fromYearGroup.stream().map(StudentService::convertYearGroupToDTO).toList();
    }

    public static List<PartyGroup> getYearGroups(List<Integer> yearGroups) {

        try (Session session = HibernateSupabaseAccess.getUpdateSessionFactory().openSession()) {
            if (yearGroups == null || yearGroups.isEmpty()) {
                return getAllYearGroups(session);
            } else {
                return getYearGroupsOfRanks(session, yearGroups);
            }
        }

    }

    public static List<PartyGroup> getAllYearGroups(Session session) {
        List<PartyGroup> resultList = session.createSelectionQuery("from PartyGroup pg " +
                        "join PartyGroupType pgt on pg.partyGroupType = pgt " +
                        "where pgt.name = :pgtName", PartyGroup.class)
                .setParameter("pgtName", YEAR_GROUP_TYPE_NAME)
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

    public static List<StudentDTO> getStudentsByName(String q) {
        return getYearGroupDTOs(new ArrayList<>()).stream().flatMap(yearGroupDTO -> yearGroupDTO.getStudentList().stream()).sorted(getYearThenNameComparator()).filter(studentDTO -> studentDTO.name().toLowerCase().contains(q.toLowerCase())).limit(100).toList();
    }

    public static List<StudentDTO> getStudentsByPartyID(List<Long> partyIDlist) {
        List<StudentDTO> studentDTOList = new ArrayList<>();
        HibernateSupabaseAccess.getUpdateSessionFactory()
                .inTransaction(session -> {
                    List<Person> responsePersonList = session.createSelectionQuery("select p " +
                                    "from Person p " +
                                    "where p.party_id IN :partyIDlist", Person.class)
                            .setParameter("partyIDlist", partyIDlist)
                            .getResultList()
                            .stream().toList();

                    responsePersonList.forEach(person ->
                    {
                        PartyGroup yearGroup = session.createSelectionQuery("from PartyGroup pg " +
                                        "join pg.membersOfGroup p " +
                                        "where p.party_id = :partyId " +
                                        "and pg.partyGroupType.name = :pgType", PartyGroup.class)
                                .setParameter("partyId", person.getParty_id())
                                .setParameter("pgType", YEAR_GROUP_TYPE_NAME)
                                .uniqueResult();

                        int yearGroupInt = getYearGroupInt(yearGroup);
                        StudentDTO studentDTO = StudentDTO.extractFromPerson(person, yearGroupInt);
                        studentDTOList.add(studentDTO);
                    });
                    session.close();
                });
        return studentDTOList;
    }

    public static PartyGroup getSingleYearGroup(Session session, Integer yearGroupRankInt) {
        return session.createSelectionQuery("from PartyGroup pg " +
                "where pg.partyGroupType.name = :partyGroupTypeName " +
                        "and pg.groupName.groupName like :yearGroupRankInt", PartyGroup.class)
                .setParameter("partyGroupTypeName", YEAR_GROUP_TYPE_NAME)
                .setParameter("yearGroupRankInt", "%" + yearGroupRankInt.toString() + "%")
                .uniqueResult();
    }
}
