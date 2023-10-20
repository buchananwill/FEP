package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductBasis;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getMaxConcurrency(ServiceProductBasis subject, CombinedCycleSubSpan combinedCycleSubSpan);

    int getConcurrency(ServiceProductBasis subject, CycleSubSpan cycleSubSpan);

    Set<LessonCycle> getCycleOverlaps(ServiceProductBasis subject, CombinedCycleSubSpan combinedCycleSubSpan);

    List<ServiceProductBasis> getAllSubjects();
}
