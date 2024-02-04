package com.futuredyme.DomainData.EducationScheduling;

import com.futuredyme.Generic.Data.ServiceScheduling.WorkProjectSeries;
import com.futuredyme.Generic.Data.Party.Person;

public class Filters {
    public static boolean cycleContainsPerson(WorkProjectSeries cycle, Person person) {
        return cycle.getServiceProductCycleEnrollments().contains(person);
    }

}
