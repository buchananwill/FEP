package com.futuredyme.EducationScheduling.Functions;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Party.Person.Person;

public class Filters {
    public static boolean cycleContainsPerson(WorkProjectSeries cycle, Person person) {
        return cycle.getServiceProductCycleEnrollments().contains(person);
    }

}
