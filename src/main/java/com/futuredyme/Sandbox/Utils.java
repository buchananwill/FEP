package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Specific.Education.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    public static Map<Person, List<ServiceProductCycleSchema>> randomiseElectives(List<Person> personList, RandomElectiveSubjects randomElectiveSubjects, ServiceProductGroup serviceProductGroup, int howMany, Map<Person, ElectiveRanking> personElectiveRankingMap) {


        return personList.stream().collect(Collectors.toMap(
                person -> person,
                person -> {
                    // Some extremely hack-y code to avoid changing the sandbox generator.
                    ElectiveRanking electiveRanking = randomElectiveSubjects.getControlledRandomElectives(howMany, serviceProductGroup);
                    electiveRanking.setConsumer(person);
                    personElectiveRankingMap.put(person, electiveRanking);
                    return electiveRanking.getListOfActiveElectives().stream().map(ServiceProductCycleOrderItem::getCourse).toList();
                }
        ));

    }

    public static List<Person> generatePersons(int numberOfPersons, RandomNameGenerator randomNameGenerator) {
        if (!randomNameGenerator.isUseEntityMap()) {
            return Stream.generate(randomNameGenerator::getNextName)
                    .limit(numberOfPersons)
                    .map(Utils::splitNames)
                    .map(array -> new Person(array[0], array[1]))
                    .toList();
        } else return Stream.generate(randomNameGenerator::getNextPersonName)
                .limit(numberOfPersons)
                .map(list -> new Person(list.get(0), list.get(1)))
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
