package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PersonCache;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.PartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.HibernateDatabaseAccess;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntitySource;
import static com.futuredyme.Sandbox.CoreTypes.YEAR_GROUP_TYPE_NAME;

public class GenerateStudentBodyWithElectives {


    public static void main(String[] args) {
        try (Session openSession = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            openSession.beginTransaction();

            RandomNameGenerator randomNameGenerator = new RandomNameGenerator();
            PersonCache personCache;
            ServiceProductGroup serviceProductGroup7;
            ServiceProductGroup serviceProductGroup8;
            ServiceProductGroup serviceProductGroup9;
            ServiceProductGroup serviceProductGroup10;
            ServiceProductGroup serviceProductGroup11;
            ServiceProductGroup serviceProductGroup12;
            ServiceProductGroup serviceProductGroup13;

            PartyGroupType yearGroupPartyGroupType = openSession.createSelectionQuery("from PartyGroupType pgt " +
                            "where pgt.name = :pgtName", PartyGroupType.class)
                    .setParameter("pgtName", YEAR_GROUP_TYPE_NAME)
                    .uniqueResult();

            personCache = new PersonCache(yearGroupPartyGroupType);



            JuddCoursePresetsFromDatabase juddCourses = new JuddCoursePresetsFromDatabase(openSession);
            serviceProductGroup7 = juddCourses.getServiceProductGroup(7);
            serviceProductGroup8 = juddCourses.getServiceProductGroup(8);
            serviceProductGroup9 = juddCourses.getServiceProductGroup(9);
            serviceProductGroup10 = juddCourses.getServiceProductGroup(10);
            serviceProductGroup11 = juddCourses.getServiceProductGroup(11);
            serviceProductGroup12 = juddCourses.getServiceProductGroup(12);
            serviceProductGroup13 = juddCourses.getServiceProductGroup(13);


            int numberOfPersonsPerYearLowerSchool = 180;
            int numberOfSixthFormPerYear = 280;
//

            // Random Year Subject choices.
            RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);


            // Random persons
            List<Person> year7Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year7Persons);
            year7Persons.forEach(person -> registerStudents(person, personCache, serviceProductGroup7));

            List<Person> year8Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year8Persons);
            year8Persons.forEach(person -> registerStudents(person, personCache, serviceProductGroup8));

            List<Person> year9Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year9Persons);
            year9Persons.forEach(person -> registerStudents(person, personCache, serviceProductGroup9));

            List<Person> year10Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year10Persons);
            year10Persons.forEach(person -> registerStudents(person, personCache, serviceProductGroup10));

            List<Person> year11Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntitySource(openSession, year11Persons);
            year11Persons.forEach(person -> registerStudents(person, personCache, serviceProductGroup11));

            List<Person> year12Persons = Utils.generatePersons(numberOfSixthFormPerYear, randomNameGenerator);
            persistEntitySource(openSession, year12Persons);
            year12Persons.forEach(person -> registerStudents(person, personCache, serviceProductGroup12));

            List<Person> year13Persons = Utils.generatePersons(numberOfSixthFormPerYear, randomNameGenerator);
            persistEntitySource(openSession, year13Persons);
            year13Persons.forEach(person -> registerStudents(person, personCache, serviceProductGroup13));


            Map<Person, ElectiveRanking> personElectiveRankingMap = new HashMap<>();
            Map<Person, List<ServiceProductCycleSchema>> year9Electives = Utils.randomiseElectives(year9Persons, randomElectiveSubjects, serviceProductGroup9, 5, personElectiveRankingMap);
            Map<Person, List<ServiceProductCycleSchema>> year10Electives = Utils.randomiseElectives(year10Persons, randomElectiveSubjects, serviceProductGroup10, 4, personElectiveRankingMap);
            Map<Person, List<ServiceProductCycleSchema>> year11Electives = Utils.randomiseElectives(year11Persons, randomElectiveSubjects, serviceProductGroup11, 4, personElectiveRankingMap);
            Map<Person, List<ServiceProductCycleSchema>> year12Electives = Utils.randomiseElectives(year12Persons, randomElectiveSubjects, serviceProductGroup12, 4, personElectiveRankingMap);
            Map<Person, List<ServiceProductCycleSchema>> year13Electives = Utils.randomiseElectives(year13Persons, randomElectiveSubjects, serviceProductGroup13, 4, personElectiveRankingMap);
            personCache.setPersonElectiveRankingMap(personElectiveRankingMap);

            ArrayList<PartyGroup> yearGroups = new ArrayList<>(personCache.getAcademicLevelYearGroupMap().values());

            ArrayList<ElectiveRanking> electiveRankings = new ArrayList<>(personElectiveRankingMap.values());


            persistEntitySource(openSession, yearGroups);
            persistEntitySource(openSession, electiveRankings);
            persistEntitySource(openSession, personCache.getUserRoleTypesMap().values().stream().toList());
            openSession.flush();

        }
    }

    public static void registerStudents(Person person, PersonCache personCache, ServiceProductGroup serviceProductGroup) {
        ServiceRoleType studentRoleType = personCache.getUserRoleTypeByName(CoreTypes.STUDENT_USER_TYPE_NAME);
        UserPartyRole studentRole = new UserPartyRole().setPartyAssignedToRole(person).setPartyRoleType(studentRoleType);
        personCache.addPartyRoleInstance(studentRole, serviceProductGroup);

    }

    private static Set<Party> getStudents(PersonCache personCache) {
        ServiceRoleType userRoleType = personCache.getUserRoleTypeByName(CoreTypes.STUDENT_USER_TYPE_NAME);

        return userRoleType.getPartyRoleInstances().stream().map(PartyRole::getPartyAssignedToRole).collect(Collectors.toSet());

    }
}
