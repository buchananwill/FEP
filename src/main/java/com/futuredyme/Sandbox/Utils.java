package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder.ServiceProductCycleOrder;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    public static Map<UserPartyRole, List<ServiceProductCycleSchema>> randomiseElectives(List<UserPartyRole> personList, RandomElectiveSubjects randomElectiveSubjects, ServiceProductGroup serviceProductGroup, int howMany, Map<UserPartyRole, ServiceProductCycleOrder> personElectiveRankingMap) {


        return personList.stream().collect(Collectors.toMap(
                person -> person,
                person -> {
                    // Some extremely hack-y code to avoid changing the sandbox generator.
                    ServiceProductCycleOrder serviceProductCycleOrder = randomElectiveSubjects.getControlledRandomElectives(howMany, serviceProductGroup);
                    serviceProductCycleOrder.setServiceUser(person);
                    personElectiveRankingMap.put(person, serviceProductCycleOrder);
                    return serviceProductCycleOrder.getListOfActiveElectives().stream().map(ServiceProductCycleOrderItem::getserviceProductCycleSchema).toList();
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
