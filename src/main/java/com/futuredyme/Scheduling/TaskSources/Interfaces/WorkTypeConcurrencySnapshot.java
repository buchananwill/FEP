package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;

import java.util.List;
import java.util.Set;

public interface WorkTypeConcurrencySnapshot<T extends LongIdentifiable> {

    Set<WorkProjectFactory> getCycleOverlapsForWorkType(Integer workTypeIndex, CycleSubspanGroupIndexDto cycleSubSpanGroup);

    List<CycleSubspanGroupIndexDto> getAllAllocatedCycleSubspanGroups(Integer workTypeIndex);

}
