package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.Elective;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.REST.AcademicScheduling.Services.AcademicDataService;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    public static Map<Person, List<Course>> randomiseElectives(List<Person> personList, RandomElectiveSubjects randomElectiveSubjects, AcademicLevel academicLevel, int howMany, Map<Person, ElectiveRanking> personElectiveRankingMap) {


        return personList.stream().collect(Collectors.toMap(
                        person -> person,
                        person -> {
                            // Some extremely hack-y code to avoid changing the sandbox generator.
                            ElectiveRanking electiveRanking = randomElectiveSubjects.getControlledRandomElectives(howMany, academicLevel);
                            electiveRanking.setConsumer(person);
                            personElectiveRankingMap.put(person, electiveRanking);
                            return electiveRanking.getListOfActiveElectives().stream().map(Elective::getCourse).toList();
                        }
                ));

    }

    public static List<Person> generatePersons(int numberOfPersons, RandomNameGenerator randomNameGenerator) {
        return Stream.generate(randomNameGenerator::getNextName)
                .limit(numberOfPersons)
                .map(Utils::splitNames)
                .map(array -> new Person(array[0], array[1]))
                .toList();
    }

    public static List<Person> generatePersonsWithAcademicLevel(int numberOfPersonsPerYear, RandomNameGenerator randomNameGenerator) {
        return Stream.generate(randomNameGenerator::getNextName)
                .limit(numberOfPersonsPerYear)
                .map(Utils::splitNames)
                .map(array -> new Person(array[0], array[1]))
                .toList();
    }

    public static String[] splitNames(String fullName) {
        return fullName.split(" ");

    }
}
