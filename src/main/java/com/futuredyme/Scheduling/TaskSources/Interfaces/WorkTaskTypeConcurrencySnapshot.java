package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.List;
import java.util.Set;

public interface WorkTaskTypeConcurrencySnapshot<T extends LongIdentifiable> {

    Set<WorkProjectSeriesFactory> getCycleOverlapsForWorkTaskType(Integer workTaskTypeIndex, CycleSubspanGroupIndexDto cycleSubSpanGroup);

    List<CycleSubspanGroupIndexDto> getAllAllocatedCycleSubspanGroups(Integer workTaskTypeIndex);

}
