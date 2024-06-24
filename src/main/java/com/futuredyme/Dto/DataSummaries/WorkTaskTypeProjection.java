package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

import java.util.Map;

public record WorkTaskTypeProjection(
        WorkTaskTypeDto workTaskTypeDto,
        Integer totalTaskVolume
) {
    public static WorkTaskTypeProjection extract(Map.Entry<WorkTaskType, Integer> workTaskTypeIntegerEntry) {
        return new WorkTaskTypeProjection(
                workTaskTypeIntegerEntry.getKey().convertToDto(),
                workTaskTypeIntegerEntry.getValue()
        );
    }
}
