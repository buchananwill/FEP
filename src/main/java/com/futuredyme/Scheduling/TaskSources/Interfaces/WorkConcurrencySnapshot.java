package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;

import java.util.List;

public interface WorkConcurrencySnapshot {

    int getConcurrency(KnowledgeDomain subject, CycleSubspan cycleSubSpan);

    List<KnowledgeDomain> getAllSubjects();

}
