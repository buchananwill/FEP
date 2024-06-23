package com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces;

import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.AllocationCostFunctions.WorkTaskTypeConcurrencyLimitFunction;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;

import java.util.List;
import java.util.Set;

public interface WorkConcurrencySnapshot {
    WorkTaskTypeConcurrencyLimitFunction getWorkTaskTypeConcurrencyLimitFunction(KnowledgeDomain knowledgeDomain, int limit, int bandwidth);

    int getPeakConcurrencyAcrossCycleSubspanGroup(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan);

    Set<WorkProjectSeries> getCycleOverlaps(KnowledgeDomain subject, CycleSubspanGroup cycleSubSpanGroup);

    List<KnowledgeDomain> getAllSubjects();

}
