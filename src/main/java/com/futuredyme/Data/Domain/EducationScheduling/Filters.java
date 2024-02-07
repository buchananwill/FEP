package com.futuredyme.Data.Domain.EducationScheduling;

import com.futuredyme.Data.Generic.ServiceScheduling.WorkProjectSeries;
import com.futuredyme.Data.Generic.Party.Person;

public class Filters {
    public static boolean cycleContainsPerson(WorkProjectSeries cycle, Person person) {
        return cycle.getServiceProductCycleEnrollments().contains(person);
    }

}
