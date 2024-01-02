package com.futuredyme.Sandbox;

import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrder;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.*;
import java.util.stream.Stream;

public class Utils {
    public static Map<UserPartyRole, List<ServiceProductSeriesSchema>> randomiseElectives(List<UserPartyRole> userPartyRoleList, RandomElectiveSubjects randomElectiveSubjects, KnowledgeLevel knowledgeLevel, int howMany, Map<UserPartyRole, CarouselOrder> personElectiveRankingMap) {
        Map<UserPartyRole, List<ServiceProductSeriesSchema>> map = new HashMap<>();

        for (UserPartyRole userPartyRole : userPartyRoleList) {
            CarouselOrder carouselOrder = randomElectiveSubjects.getControlledRandomElectives(howMany, knowledgeLevel, userPartyRole);
            carouselOrder.setServiceUser(userPartyRole);
            personElectiveRankingMap.put(userPartyRole, carouselOrder);
            List<ServiceProductSeriesSchema> cycleSchemas = carouselOrder.getListOfActiveElectives().stream().map(CarouselOrderItem::getserviceProductCycleSchema).toList();

            map.put(userPartyRole, cycleSchemas);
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
}
