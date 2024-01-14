package com.futuredyme.Sandbox;

import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrder;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.*;
import java.util.stream.Stream;

public class Utils {
    public static Map<UserRole, List<ServiceProductSeriesSchema>> randomiseElectives(List<UserRole> userRoleList, RandomElectiveSubjects randomElectiveSubjects, KnowledgeLevel knowledgeLevel, int howMany, Map<UserRole, CarouselOrder> personElectiveRankingMap) {
        Map<UserRole, List<ServiceProductSeriesSchema>> map = new HashMap<>();

        for (UserRole userRole : userRoleList) {
            CarouselOrder carouselOrder = randomElectiveSubjects.getControlledRandomElectives(howMany, knowledgeLevel, userRole);
            carouselOrder.setServiceUser(userRole);
            personElectiveRankingMap.put(userRole, carouselOrder);
            List<ServiceProductSeriesSchema> cycleSchemas = carouselOrder.getListOfActiveElectives().stream().map(CarouselOrderItem::getserviceProductSeriesSchema).toList();

            map.put(userRole, cycleSchemas);
        }

        return map;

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

    public static List<String> stringCsvToList(String csv) {
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .toList();
    }

}
