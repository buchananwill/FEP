package com.futuredyme.DomainData.EducationScheduling;

import com.futuredyme.GenericData.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;

public class Filters {
    public static boolean cycleContainsPerson(ServiceProductCycle cycle, Person person) {
        return cycle.getServiceProductCycleEnrollments().contains(person);
    }

}
