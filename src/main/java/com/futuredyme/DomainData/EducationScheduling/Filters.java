package com.futuredyme.DomainData.EducationScheduling;

import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;

public class Filters {
    public static boolean cycleContainsPerson(ServiceProductSeries cycle, Person person) {
        return cycle.getServiceProductCycleEnrollments().contains(person);
    }

}
