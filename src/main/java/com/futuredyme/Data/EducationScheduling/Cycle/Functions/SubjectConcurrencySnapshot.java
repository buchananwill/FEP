package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ConceptualEntities.ConceptualAsset;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getMaxConcurrency(ConceptualAsset subject, CombinedCycleSubSpan combinedCycleSubSpan);

    int getConcurrency(ConceptualAsset subject, CycleSubSpan cycleSubSpan);

    Set<LessonCycle> getCycleOverlaps(ConceptualAsset subject, CombinedCycleSubSpan combinedCycleSubSpan);

    List<ConceptualAsset> getAllSubjects();
}
