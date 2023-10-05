package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Party.Type.Person;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    public static Map<Person, Set<Course>> randomiseElectives(List<Person> personList, RandomElectiveSubjects randomElectiveSubjects, YearGroup yearGroup, int howMany) {

        return personList.stream().collect(Collectors.toMap(
                        person -> person,
                        person -> new HashSet<>(randomElectiveSubjects.getControlledRandomElectives(howMany, yearGroup))
                )
        );
    }

    public static List<Person> generatePersons(int numberOfPersonsPerYear, RandomNameGenerator randomNameGenerator) {
        return Stream.generate(randomNameGenerator::getNextName)
                .limit(numberOfPersonsPerYear)
                .map(Utils::splitNames)
                .map(array -> new Person(array[0], array[1]))
                .toList();
    }

    public static List<Person> generatePersonsWithAcademicLevel(int numberOfPersonsPerYear, RandomNameGenerator randomNameGenerator, YearGroup yearGroup, JuddCoursePresets coursePresets) {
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
