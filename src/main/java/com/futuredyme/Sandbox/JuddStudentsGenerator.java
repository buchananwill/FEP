package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PersonCache;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.REST.AcademicScheduling.Services.AcademicDataService;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntityList;
import static com.futuredyme.Sandbox.CoreTypes.*;

public class JuddStudentsGenerator {


    private ServiceRoleType educationServiceRoleType;

    public JuddStudentsGenerator(ServiceRoleType educationServiceRoleType) {
        this.educationServiceRoleType = educationServiceRoleType;
    }

    public static void main(String[] args) {
        try (Session openSession = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            openSession.beginTransaction();

            ServiceRoleType serviceRoleTypeOfEducation = AcademicDataService.getUniquelyNamedEntityByName(openSession, EDUCATION_SERVICE_ROLE_TYPE, ServiceRoleType.class);
            JuddStudentsGenerator studentsGenerator = new JuddStudentsGenerator(serviceRoleTypeOfEducation);

            RandomNameGenerator randomNameGenerator = new RandomNameGenerator(openSession);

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

            List<UserPartyRole> allStudents = new ArrayList<>();

            // Random persons
            List<Person> year7Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntityList(openSession, year7Persons);
            year7Persons.stream().map(studentsGenerator::registerStudent).forEach(allStudents::add);

            List<Person> year8Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntityList(openSession, year8Persons);
            year8Persons.stream().map(studentsGenerator::registerStudent).forEach(allStudents::add);;

            List<Person> year9Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntityList(openSession, year9Persons);
            year9Persons.stream().map(studentsGenerator::registerStudent).forEach(allStudents::add);;

            List<Person> year10Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntityList(openSession, year10Persons);
            year10Persons.stream().map(studentsGenerator::registerStudent).forEach(allStudents::add);;

            List<Person> year11Persons = Utils.generatePersons(numberOfPersonsPerYearLowerSchool, randomNameGenerator);
            persistEntityList(openSession, year11Persons);
            year11Persons.stream().map(studentsGenerator::registerStudent).forEach(allStudents::add);;

            List<Person> year12Persons = Utils.generatePersons(numberOfSixthFormPerYear, randomNameGenerator);
            persistEntityList(openSession, year12Persons);
            year12Persons.stream().map(studentsGenerator::registerStudent).forEach(allStudents::add);;

            List<Person> year13Persons = Utils.generatePersons(numberOfSixthFormPerYear, randomNameGenerator);
            persistEntityList(openSession, year13Persons);
            year13Persons.stream().map(studentsGenerator::registerStudent).forEach(allStudents::add);;


            Map<Person, ElectiveRanking> personElectiveRankingMap = new HashMap<>();
            Map<Person, List<ServiceProductCycleSchema>> year9Electives = Utils.randomiseElectives(year9Persons, randomElectiveSubjects, serviceProductGroup9, 5, personElectiveRankingMap);
            Map<Person, List<ServiceProductCycleSchema>> year10Electives = Utils.randomiseElectives(year10Persons, randomElectiveSubjects, serviceProductGroup10, 4, personElectiveRankingMap);
            Map<Person, List<ServiceProductCycleSchema>> year11Electives = Utils.randomiseElectives(year11Persons, randomElectiveSubjects, serviceProductGroup11, 4, personElectiveRankingMap);
            Map<Person, List<ServiceProductCycleSchema>> year12Electives = Utils.randomiseElectives(year12Persons, randomElectiveSubjects, serviceProductGroup12, 4, personElectiveRankingMap);
            Map<Person, List<ServiceProductCycleSchema>> year13Electives = Utils.randomiseElectives(year13Persons, randomElectiveSubjects, serviceProductGroup13, 4, personElectiveRankingMap);




            ArrayList<ElectiveRanking> electiveRankings = new ArrayList<>(personElectiveRankingMap.values());


//            persistEntitySource(openSession, yearGroups);
            persistEntityList(openSession, electiveRankings);
            persistEntityList(openSession, allStudents);
//            persistEntitySource(openSession, personCache.getUserRoleTypesMap().values().stream().toList());
            openSession.flush();

        }
    }

    public UserPartyRole registerStudent(Person person) {

        return new UserPartyRole().setPartyRoleType(this.educationServiceRoleType).setPartyAssignedToRole(person).setRoleName(STUDENT_USER_ROLE_NAME);


    }

    private static Set<Party> getStudents(PersonCache personCache) {
        ServiceRoleType userRoleType = personCache.getUserRoleTypeByName(CoreTypes.STUDENT_USER_ROLE_NAME);

        return userRoleType.getPartyRoleInstances().stream().map(ServicePartyRole::getPartyAssignedToRole).collect(Collectors.toSet());

    }
}
