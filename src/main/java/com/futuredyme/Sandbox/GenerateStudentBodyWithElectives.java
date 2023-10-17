package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyRoleType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PersonCache;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.Specific.Groups.YearPartyGroup;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.Session;

import java.util.*;

import static com.futuredyme.Data.Generic.PhysicalEntities.Party.TestPersistence.persistEntitySource;

public class GenerateStudentBodyWithElectives {

    public static void main(String[] args) {
        try (Session openSession = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            openSession.beginTransaction();

            RandomNameGenerator randomNameGenerator = new RandomNameGenerator();
            PersonCache personCache;
            AcademicLevel academicLevel7;
            AcademicLevel academicLevel8;
            AcademicLevel academicLevel9;
            AcademicLevel academicLevel10;
            AcademicLevel academicLevel11;
            AcademicLevel academicLevel12;
            AcademicLevel academicLevel13;


            personCache = new PersonCache();


            JuddCoursePresetsFromDatabase juddCourses = new JuddCoursePresetsFromDatabase(openSession);
            academicLevel7 = juddCourses.getAcademicLevel(7);
            academicLevel8 = juddCourses.getAcademicLevel(8);
            academicLevel9 = juddCourses.getAcademicLevel(9);
            academicLevel10 = juddCourses.getAcademicLevel(10);
            academicLevel11 = juddCourses.getAcademicLevel(11);
            academicLevel12 = juddCourses.getAcademicLevel(12);
            academicLevel13 = juddCourses.getAcademicLevel(13);


            int numberOfPersonsPerYearLowerSchool = 180;
            int numberOfSixthFormPerYear = 280;
//

            // Random Year Subject choices.
            RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);


            // Random persons
            List<Person> year7Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year7Persons);
            year7Persons.forEach(person -> registerStudents(person, personCache, academicLevel7));

            List<Person> year8Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year8Persons);
            year8Persons.forEach(person -> registerStudents(person, personCache, academicLevel8));

            List<Person> year9Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year9Persons);
            year9Persons.forEach(person -> registerStudents(person, personCache, academicLevel9));

            List<Person> year10Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year10Persons);
            year10Persons.forEach(person -> registerStudents(person, personCache, academicLevel10));

            List<Person> year11Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year11Persons);
            year11Persons.forEach(person -> registerStudents(person, personCache, academicLevel11));

            List<Person> year12Persons = Utils.generatePersons(numberOfSixthFormPerYear, randomNameGenerator);
            persistEntitySource(openSession, year12Persons);
            year12Persons.forEach(person -> registerStudents(person, personCache, academicLevel12));

            List<Person> year13Persons = Utils.generatePersons(numberOfSixthFormPerYear, randomNameGenerator);
            persistEntitySource(openSession, year13Persons);
            year13Persons.forEach(person -> registerStudents(person, personCache, academicLevel13));


            Map<Person, ElectiveRanking> personElectiveRankingMap = new HashMap<>();
            Map<Person, List<Course>> year9Electives = Utils.randomiseElectives(year9Persons, randomElectiveSubjects, academicLevel9, 5, personElectiveRankingMap);
            Map<Person, List<Course>> year10Electives = Utils.randomiseElectives(year10Persons, randomElectiveSubjects, academicLevel10, 4, personElectiveRankingMap);
            Map<Person, List<Course>> year11Electives = Utils.randomiseElectives(year11Persons, randomElectiveSubjects, academicLevel11, 4, personElectiveRankingMap);
            Map<Person, List<Course>> year12Electives = Utils.randomiseElectives(year12Persons, randomElectiveSubjects, academicLevel12, 4, personElectiveRankingMap);
            Map<Person, List<Course>> year13Electives = Utils.randomiseElectives(year13Persons, randomElectiveSubjects, academicLevel13, 4, personElectiveRankingMap);
            personCache.setPersonElectiveRankingMap(personElectiveRankingMap);

            ArrayList<YearPartyGroup> yearGroups = new ArrayList<>(personCache.getAcademicLevelYearGroupMap().values());

            ArrayList<ElectiveRanking> electiveRankings = new ArrayList<>(personElectiveRankingMap.values());


            persistEntitySource(openSession, yearGroups);
            persistEntitySource(openSession, electiveRankings);
            persistEntitySource(openSession, personCache.getDeclarativeRoles().values().stream().toList());
            openSession.flush();

        }
    }

    public static void registerStudents(Person person, PersonCache personCache, AcademicLevel academicLevel) {
        personCache.addPerson(person, academicLevel);
        getStudents(personCache).add(person);
    }

    private static Set<Party> getStudents(PersonCache personCache) {
        PartyRole partyRole = personCache.getDeclarativeRoleByName("student");
        if (partyRole ==null) {
            partyRole = new PartyRole();
            partyRole.setPartyRoleType(new PartyRoleType("service user"));
            partyRole.setRoleName("student");
            personCache.putDeclarativeRoleByName(partyRole);
        }
        return partyRole.getDeclaredParties();

    }
}
