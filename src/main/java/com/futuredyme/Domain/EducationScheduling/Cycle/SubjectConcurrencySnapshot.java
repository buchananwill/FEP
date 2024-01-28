package com.futuredyme.Domain.EducationScheduling.Cycle;

import com.futuredyme.Generic.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.Generic.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.Generic.Timetables.Models.CycleSubspan;
import com.futuredyme.Generic.Services.ProductTypeAttributes.KnowledgeDomain;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan);

    Set<ServiceProductSeries> getCycleOverlaps(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    List<KnowledgeDomain> getAllSubjects();
}
