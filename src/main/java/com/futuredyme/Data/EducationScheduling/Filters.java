package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;

public class Filters {
    public static boolean cycleContainsPerson(ServiceProductCycle cycle, Person person) {
        return cycle.getServiceProviderToUserRelationships().contains(person);
    }

}
