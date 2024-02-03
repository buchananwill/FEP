package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.Generic.Data.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.Generic.Data.Models.CycleSubspanGroup;
import com.futuredyme.Generic.Data.Models.CycleSubspan;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeDomain;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan);

    Set<ServiceProductSeries> getCycleOverlaps(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    List<KnowledgeDomain> getAllSubjects();
}
