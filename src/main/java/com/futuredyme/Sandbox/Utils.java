package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    public static Map<Person, Set<Course>> randomiseElectives(List<Person> personList, RandomElectiveSubjects randomElectiveSubjects, JuddYearGroup juddYearGroup, int howMany, Map<Person, ElectiveRanking> personElectiveRankingMap) {

        return personList.stream().collect(Collectors.toMap(
                        person -> person,
                        person -> {
                            // Some extremely hack-y code to avoid changing the sandbox generator.
                            ElectiveRanking electiveRanking = new ElectiveRanking();
                            electiveRanking.setConsumer(person);
                            List<Course> controlledRandomElectives = randomElectiveSubjects.getControlledRandomElectives(howMany, juddYearGroup);
                            controlledRandomElectives.forEach(electiveRanking::addCourse);
                            personElectiveRankingMap.put(person, electiveRanking);
                            return new HashSet<>(controlledRandomElectives);}
                )
        );
    }

    public static List<Person> generatePersons(int numberOfPersons, RandomNameGenerator randomNameGenerator) {
        return Stream.generate(randomNameGenerator::getNextName)
                .limit(numberOfPersons)
                .map(Utils::splitNames)
                .map(array -> new Person(array[0], array[1]))
                .toList();
    }

    public static List<Person> generatePersonsWithAcademicLevel(int numberOfPersonsPerYear, RandomNameGenerator randomNameGenerator, JuddYearGroup juddYearGroup, JuddCoursePresets coursePresets) {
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
