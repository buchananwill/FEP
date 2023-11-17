package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Services.ServiceCategory;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(ServiceCategory subject, CycleSubspanGroup cycleSubSpanGroup);

    int getConcurrency(ServiceCategory subject, CycleSubspan cycleSubSpan);

    Set<ServiceProductCycle> getCycleOverlaps(ServiceCategory subject, CycleSubspanGroup cycleSubSpanGroup);

    List<ServiceCategory> getAllSubjects();
}
