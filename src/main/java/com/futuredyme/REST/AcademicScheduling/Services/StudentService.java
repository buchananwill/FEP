package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.REST.AcademicScheduling.DTO.Student;
import com.futuredyme.REST.AcademicScheduling.DTO.YearGroup;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.FlushMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class StudentService {
    public static List<Student> getStudents() {
        List<YearGroup> yearGroups = getYearGroups();
        return yearGroups.stream().flatMap(yearGroup -> yearGroup.getStudentList().stream()).sorted(getYearThenNameComparator()).limit(100).toList();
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


    public static List<YearGroup> getYearGroups() {
        SessionFactory updateSession = HibernateDatabaseAccess.getUpdateSession();
        Session session = updateSession.openSession();

        List<com.futuredyme.Data.Specific.Groups.YearGroup> fromYearGroup = session.createSelectionQuery("from YearGroup", com.futuredyme.Data.Specific.Groups.YearGroup.class).setHibernateFlushMode(FlushMode.AUTO).getResultList();

        List<YearGroup> list = fromYearGroup.stream().map(StudentService::convertYearGroupToDTO).toList();
        session.close();

        return list;
    }

    private static YearGroup convertYearGroupToDTO(com.futuredyme.Data.Specific.Groups.YearGroup yearGroup) {
        YearGroup yearGroupDTO = new YearGroup();
        List<Student> studentList = new ArrayList<>();
        yearGroupDTO.setAcademicLevel("Year " + yearGroup.getAcademicLevel().getRank());
        yearGroup.getMembersOfGroup().stream().filter(party -> party.getClass().equals(Person.class)).map(party -> (Person) party).map(StudentService::convertPersonToStudent).forEach(student -> {
            student.setYearGroup(yearGroup.getAcademicLevel().getRank());
            studentList.add(student);
        });
        yearGroupDTO.setStudentList(studentList);
        return yearGroupDTO;
    }

    public static List<Student> getStudentsByName(String q) {
        return getYearGroups().stream().flatMap(yearGroup -> yearGroup.getStudentList().stream()).sorted(getYearThenNameComparator()).filter(student -> student.getName().toLowerCase().contains(q.toLowerCase())).limit(100).toList();

    }
}
