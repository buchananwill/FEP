package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Specific.Groups.YearGroup;
import com.futuredyme.REST.AcademicScheduling.DTO.Student;
import com.futuredyme.REST.AcademicScheduling.DTO.YearGroupDTO;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class StudentService {
    public static List<Student> getStudents() {
        List<YearGroupDTO> yearGroupDTOS = getYearGroupDTOs(new ArrayList<>());
        return yearGroupDTOS.stream().flatMap(yearGroupDTO -> yearGroupDTO.getStudentList().stream()).sorted(getYearThenNameComparator()).limit(100).toList();
    }

    private static Student convertPersonToStudent(Person person) {
        Student student = new Student();
        student.setName(person.getPersonalName() + " " + person.getFamilyName());
        student.setId(person.getParty_id());
        return student;
    }

    private static Comparator<Student> getYearThenNameComparator() {
        return Comparator.comparing(Student::getYearGroup).thenComparing(Student::getName);
    }


    public static List<YearGroupDTO> getYearGroupDTOs(List<Integer> yearGroupRankList) {
        List<YearGroup> fromYearGroup;
        fromYearGroup = getYearGroups(yearGroupRankList);

        return fromYearGroup.stream().map(StudentService::convertYearGroupToDTO).toList();
    }

    public static List<YearGroup> getYearGroups(List<Integer> yearGroups) {

        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            if (yearGroups == null || yearGroups.isEmpty()) {
                return getAllYearGroups(session);
            } else {
                return getYearGroupsOfRanks(session, yearGroups);
            }
        }

    }

    public static List<YearGroup> getAllYearGroups(Session session) {
        return session.createSelectionQuery("from YearGroup", YearGroup.class).getResultList();
    }

    public static List<YearGroup> getYearGroupsOfRanks(Session session, List<Integer> yearGroups) {
        return session.createSelectionQuery("select yg from YearGroup yg " +
                        "join yg.academicLevel al " +
                        "where al.academicLevelId in :yearGroupRanks", YearGroup.class)
                .setParameter("yearGroupRanks", yearGroups)
                .getResultList();
    }

    private static YearGroupDTO convertYearGroupToDTO(YearGroup yearGroup) {
        YearGroupDTO yearGroupDTO = new YearGroupDTO();
        List<Student> studentList = new ArrayList<>();
        yearGroupDTO.setAcademicLevel("Year " + yearGroup.getAcademicLevel().getAcademicLevelId());
        yearGroup.getMembersOfGroup().stream().filter(party -> party.getClass().equals(Person.class)).map(party -> (Person) party).map(StudentService::convertPersonToStudent).forEach(student -> {
            student.setYearGroup(yearGroup.getAcademicLevel().getAcademicLevelId());
            studentList.add(student);
        });
        yearGroupDTO.setStudentList(studentList);
        return yearGroupDTO;
    }

    public static List<Student> getStudentsByName(String q) {
        return getYearGroupDTOs(new ArrayList<>()).stream().flatMap(yearGroupDTO -> yearGroupDTO.getStudentList().stream()).sorted(getYearThenNameComparator()).filter(student -> student.getName().toLowerCase().contains(q.toLowerCase())).limit(100).toList();

    }

}
