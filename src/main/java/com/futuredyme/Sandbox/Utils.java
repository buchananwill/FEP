package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    public static Map<UserPartyRole, List<ServiceProductCycleSchema>> randomiseElectives(List<UserPartyRole> userPartyRoleList, RandomElectiveSubjects randomElectiveSubjects, KnowledgeLevel knowledgeLevel, int howMany, Map<UserPartyRole, ServiceProductCycleOrder> personElectiveRankingMap) {
        Map<UserPartyRole, List<ServiceProductCycleSchema>> map = new HashMap<>();

        for (UserPartyRole userPartyRole : userPartyRoleList) {
            ServiceProductCycleOrder serviceProductCycleOrder = randomElectiveSubjects.getControlledRandomElectives(howMany, knowledgeLevel, userPartyRole);
            serviceProductCycleOrder.setServiceUser(userPartyRole);
            personElectiveRankingMap.put(userPartyRole, serviceProductCycleOrder);
            List<ServiceProductCycleSchema> cycleSchemas = serviceProductCycleOrder.getListOfActiveElectives().stream().map(ServiceProductCycleOrderItem::getserviceProductCycleSchema).toList();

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
