package com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces;

import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;

import java.util.List;

public interface WorkConcurrencySnapshot {

    int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan);

    List<KnowledgeDomain> getAllSubjects();

}
