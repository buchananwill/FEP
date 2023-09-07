package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.util.Set;

public interface RaisePriorityAllocation {
    void priorityAllocation(Set<CycleFactory> priorityFactories, Set<LessonTime> specifiedLessonTimes, AbstractCycleBox<? extends Person> requestSource);
}
