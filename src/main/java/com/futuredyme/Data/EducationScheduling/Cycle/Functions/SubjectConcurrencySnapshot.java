package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan);

    Set<ServiceProductCycle> getCycleOverlaps(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    List<KnowledgeDomain> getAllSubjects();
}
