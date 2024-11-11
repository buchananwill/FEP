package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.util.List;
import java.util.Set;

public interface WorkTaskTypeConcurrencySnapshot<T extends LongIdentifiable> {

    Set<WorkProjectSeries> getCycleOverlaps(WorkTaskType workTaskType, CycleSubspanGroup cycleSubSpanGroup);

    List<CycleSubspanGroup> getAllAllocatedCycleSubspanGroups(WorkTaskType workTaskType);

}
