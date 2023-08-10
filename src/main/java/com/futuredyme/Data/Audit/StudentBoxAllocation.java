package com.futuredyme.Data.Audit;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;

public record StudentBoxAllocation(Person allocatedStudent, LessonCycle allocatedCycle) {
}
