package com.futuredyme.DomainData.EducationScheduling;

import com.futuredyme.Generic.Data.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.Generic.Data.Party.Person;

public class Filters {
    public static boolean cycleContainsPerson(ServiceProductSeries cycle, Person person) {
        return cycle.getServiceProductCycleEnrollments().contains(person);
    }

}
