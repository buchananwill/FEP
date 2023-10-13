package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.Party.Role.DeclarativeRole;
import com.futuredyme.Data.Generic.Party.Role.Transactional.ServiceUser;
import com.futuredyme.Data.Generic.Party.Type.Party;
import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Generic.Party.Type.PersonRegistry;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.Specific.Groups.YearGroup;
import com.futuredyme.REST.AcademicScheduling.Services.AcademicDataService;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.*;

import static com.futuredyme.Data.Generic.Party.TestPersistence.persistEntitySource;

public class GenerateStudentBodyWithElectives {

    public static void main(String[] args) {
        try (Session openSession = HibernateDatabaseAccess.getUpdateSession().openSession()) {
            openSession.beginTransaction();

            RandomNameGenerator randomNameGenerator = new RandomNameGenerator();
            PersonRegistry personRegistry;
            AcademicLevel academicLevel7;
            AcademicLevel academicLevel8;
            AcademicLevel academicLevel9;
            AcademicLevel academicLevel10;
            AcademicLevel academicLevel11;
            AcademicLevel academicLevel12;
            AcademicLevel academicLevel13;


            personRegistry = new PersonRegistry();


            JuddCoursePresetsFromDatabase juddCourses = new JuddCoursePresetsFromDatabase(openSession);
            academicLevel7 = juddCourses.getAcademicLevel(7);
            academicLevel8 = juddCourses.getAcademicLevel(8);
            academicLevel9 = juddCourses.getAcademicLevel(9);
            academicLevel10 = juddCourses.getAcademicLevel(10);
            academicLevel11 = juddCourses.getAcademicLevel(11);
            academicLevel12 = juddCourses.getAcademicLevel(12);
            academicLevel13 = juddCourses.getAcademicLevel(13);


            int numberOfPersonsPerYear = 180;
//

            // Random Year Subject choices.
            RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);


            // Random persons
            List<Person> year7Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
            year7Persons.forEach(person -> registerStudents(person, personRegistry, academicLevel7));

            List<Person> year8Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
            year8Persons.forEach(person -> registerStudents(person, personRegistry, academicLevel8));

            List<Person> year9Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
            year9Persons.forEach(person -> registerStudents(person, personRegistry, academicLevel9));

            List<Person> year10Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
            year10Persons.forEach(person -> registerStudents(person, personRegistry, academicLevel10));

            List<Person> year11Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
            year11Persons.forEach(person -> registerStudents(person, personRegistry, academicLevel11));

            List<Person> year12Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
            year12Persons.forEach(person -> registerStudents(person, personRegistry, academicLevel12));

            List<Person> year13Persons = Utils.generatePersons(numberOfPersonsPerYear, randomNameGenerator);
            year13Persons.forEach(person -> registerStudents(person, personRegistry, academicLevel13));


            Map<Person, ElectiveRanking> personElectiveRankingMap = new HashMap<>();
            Map<Person, List<Course>> year9Electives = Utils.randomiseElectives(year9Persons, randomElectiveSubjects, academicLevel9, 5, personElectiveRankingMap);
            Map<Person, List<Course>> year10Electives = Utils.randomiseElectives(year10Persons, randomElectiveSubjects, academicLevel10, 4, personElectiveRankingMap);
            Map<Person, List<Course>> year11Electives = Utils.randomiseElectives(year11Persons, randomElectiveSubjects, academicLevel11, 4, personElectiveRankingMap);
            Map<Person, List<Course>> year12Electives = Utils.randomiseElectives(year12Persons, randomElectiveSubjects, academicLevel12, 4, personElectiveRankingMap);
            Map<Person, List<Course>> year13Electives = Utils.randomiseElectives(year13Persons, randomElectiveSubjects, academicLevel13, 4, personElectiveRankingMap);
            personRegistry.setPersonElectiveRankingMap(personElectiveRankingMap);

            ArrayList<YearGroup> yearGroups = new ArrayList<>(personRegistry.getAcademicLevelYearGroupMap().values());

            ArrayList<ElectiveRanking> electiveRankings = new ArrayList<>(personElectiveRankingMap.values());


            persistEntitySource(openSession, yearGroups);
            persistEntitySource(openSession, electiveRankings);
            persistEntitySource(openSession, personRegistry.getDeclarativeRoles().values().stream().toList());
            openSession.flush();
            
        }
    }

    public static void registerStudents(Person person, PersonRegistry personRegistry, AcademicLevel academicLevel) {
        personRegistry.addPerson(person, academicLevel);
        getStudents(personRegistry).add(person);
    }

    private static Set<Party> getStudents(PersonRegistry personRegistry) {
        DeclarativeRole declarativeRole = personRegistry.getDeclarativeRoleByName("student");
        if (declarativeRole==null) {
            declarativeRole = new ServiceUser();
            declarativeRole.setRoleName("student");
            personRegistry.putDeclarativeRoleByName(declarativeRole);
        }
        return declarativeRole.getQualifiedParties();

    }
}
