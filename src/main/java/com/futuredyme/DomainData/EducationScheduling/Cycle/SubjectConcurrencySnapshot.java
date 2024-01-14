package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan);

    Set<ServiceProductSeries> getCycleOverlaps(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    List<KnowledgeDomain> getAllSubjects();
}
