package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Scheduling.LessonTime;

import java.util.Set;

public interface RaisePriorityAllocation {
    void priorityAllocation(Set<CycleFactory> priorityFactories, Set<LessonTime> specifiedLessonTimes);
}
