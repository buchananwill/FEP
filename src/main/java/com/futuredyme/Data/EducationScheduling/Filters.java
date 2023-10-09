package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.Generic.Party.Type.Person;

public class Filters {
    public static boolean cycleContainsPerson(LessonCycle cycle, Person person) {
        return cycle.getEnrolledPersons().contains(person);
    }

}
