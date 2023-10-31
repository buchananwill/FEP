package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getMaxConcurrency(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan);

    int getConcurrency(ServiceProductCategory subject, CycleSubSpan cycleSubSpan);

    Set<LessonCycle> getCycleOverlaps(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan);

    List<ServiceProductCategory> getAllSubjects();
}
