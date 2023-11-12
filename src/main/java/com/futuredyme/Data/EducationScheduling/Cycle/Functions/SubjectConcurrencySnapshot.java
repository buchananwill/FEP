package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(ServiceProductCategory subject, CycleSubspanGroup cycleSubSpanGroup);

    int getConcurrency(ServiceProductCategory subject, CycleSubspan cycleSubSpan);

    Set<ServiceProductCycle> getCycleOverlaps(ServiceProductCategory subject, CycleSubspanGroup cycleSubSpanGroup);

    List<ServiceProductCategory> getAllSubjects();
}
