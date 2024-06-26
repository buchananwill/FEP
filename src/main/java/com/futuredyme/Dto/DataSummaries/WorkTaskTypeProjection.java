package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

import java.util.Map;

public record WorkTaskTypeProjection(
        Long id,
        Integer totalTaskVolume
) {
    public static WorkTaskTypeProjection extract(Map.Entry<WorkTaskType, Integer> workTaskTypeIntegerEntry) {
        return new WorkTaskTypeProjection(
                workTaskTypeIntegerEntry.getKey().getId(),
                workTaskTypeIntegerEntry.getValue()
        );
    }
}
