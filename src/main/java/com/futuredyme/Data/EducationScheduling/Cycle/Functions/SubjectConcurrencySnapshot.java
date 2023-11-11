package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;

import java.util.List;
import java.util.Set;

public interface SubjectConcurrencySnapshot {
    int getPeakConcurrencyAcrossThisCombinedCycleSubSpan(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan);

    int getConcurrency(ServiceProductCategory subject, CycleSubspan cycleSubSpan);

    Set<ServiceProductCycle> getCycleOverlaps(ServiceProductCategory subject, CombinedCycleSubSpan combinedCycleSubSpan);

    List<ServiceProductCategory> getAllSubjects();
}
