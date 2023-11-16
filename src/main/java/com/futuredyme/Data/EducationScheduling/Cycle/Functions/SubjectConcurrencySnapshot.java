package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Services.ServiceProductType;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(ServiceProductType subject, CycleSubspanGroup cycleSubSpanGroup);

    int getConcurrency(ServiceProductType subject, CycleSubspan cycleSubSpan);

    Set<ServiceProductCycle> getCycleOverlaps(ServiceProductType subject, CycleSubspanGroup cycleSubSpanGroup);

    List<ServiceProductType> getAllSubjects();
}
