package com.futuredyme.Data.Audit;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.Scheduling.LessonTime;

public record LessonTimeAllocation(LessonTime allocatedTime, LessonCycle allocatedCycle) {

}
