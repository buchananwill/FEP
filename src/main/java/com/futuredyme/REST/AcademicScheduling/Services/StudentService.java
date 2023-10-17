package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Specific.Groups.YearPartyGroup;
import com.futuredyme.REST.AcademicScheduling.DTO.StudentDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.YearGroupDTO;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class StudentService {
    public static List<StudentDTO> getStudents() {
        List<YearGroupDTO> yearGroupDTOS = getYearGroupDTOs(new ArrayList<>());
        return yearGroupDTOS.stream().flatMap(yearGroupDTO -> yearGroupDTO.getStudentList().stream()).sorted(getYearThenNameComparator()).limit(100).toList();
    }

    private static StudentDTO convertPersonToStudent(Person person) {
        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setName(person.getPersonalName() + " " + person.getFamilyName());
        studentDTO.setId(person.getParty_id());
        return studentDTO;
    }

    private static Comparator<StudentDTO> getYearThenNameComparator() {
        return Comparator.comparing(StudentDTO::getYearGroup).thenComparing(StudentDTO::getName);
    }


    public static List<YearGroupDTO> getYearGroupDTOs(List<Integer> yearGroupRankList) {
        List<YearPartyGroup> fromYearGroup;
        fromYearGroup = getYearGroups(yearGroupRankList);

        return fromYearGroup.stream().map(StudentService::convertYearGroupToDTO).toList();
    }

    public static List<YearPartyGroup> getYearGroups(List<Integer> yearGroups) {

        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            if (yearGroups == null || yearGroups.isEmpty()) {
                return getAllYearGroups(session);
            } else {
                return getYearGroupsOfRanks(session, yearGroups);
            }
        }

    }

    public static List<YearPartyGroup> getAllYearGroups(Session session) {
        return session.createSelectionQuery("from YearPartyGroup", YearPartyGroup.class).getResultList();
    }

    public static List<YearPartyGroup> getYearGroupsOfRanks(Session session, List<Integer> yearGroups) {
        return session.createSelectionQuery("select yg from YearPartyGroup yg " +
                        "join yg.academicLevel al " +
                        "where al.academicLevelId in :yearGroupRanks", YearPartyGroup.class)
                .setParameter("yearGroupRanks", yearGroups)
                .getResultList();
    }

    private static YearGroupDTO convertYearGroupToDTO(YearPartyGroup yearGroup) {
        YearGroupDTO yearGroupDTO = new YearGroupDTO();
        List<StudentDTO> studentDTOList = new ArrayList<>();
        yearGroupDTO.setAcademicLevel("Year " + yearGroup.getAcademicLevel().getAcademicLevelId());
        yearGroup.getMembersOfGroup().stream().filter(party -> party.getClass().equals(Person.class)).map(party -> (Person) party).map(StudentService::convertPersonToStudent).forEach(studentDTO -> {
            studentDTO.setYearGroup(yearGroup.getAcademicLevel().getAcademicLevelId());
            studentDTOList.add(studentDTO);
        });
        yearGroupDTO.setStudentList(studentDTOList);
        return yearGroupDTO;
    }

    public static List<StudentDTO> getStudentsByName(String q) {
        return getYearGroupDTOs(new ArrayList<>()).stream().flatMap(yearGroupDTO -> yearGroupDTO.getStudentList().stream()).sorted(getYearThenNameComparator()).filter(studentDTO -> studentDTO.getName().toLowerCase().contains(q.toLowerCase())).limit(100).toList();
    }

    public static List<StudentDTO> getStudentsByPartyID(List<Long> partyIDlist) {
        List<StudentDTO> studentDTOList = new ArrayList<>();
        HibernateDatabaseAccess.getUpdateSessionFactory()
                .inTransaction(session -> {
                    List<StudentDTO> responseStudentDTOListDTO = session.createSelectionQuery("select p " +
                                    "from Person p " +
                                    "where p.party_id IN :partyIDlist", Person.class)
                            .setParameter("partyIDlist", partyIDlist)
                            .getResultList()
                                    .stream().map(StudentService::convertPersonToStudent).toList();
                    studentDTOList.addAll(responseStudentDTOListDTO);
                });
        HibernateDatabaseAccess.getUpdateSessionFactory()
                .inTransaction(session -> {
                    studentDTOList.forEach(studentDTO -> {
                        int academicLevel = session.createSelectionQuery("select yg.academicLevel.academicLevelId " +
                                        "from YearPartyGroup yg " +
                                        "join yg.membersOfGroup p " +
                                        "where p.party_id = :partyId", Integer.class)
                                .setParameter("partyId", studentDTO.getId())
                                .uniqueResult();
                        studentDTO.setYearGroup(academicLevel);
                    });
                });
        return studentDTOList;
    }

}
