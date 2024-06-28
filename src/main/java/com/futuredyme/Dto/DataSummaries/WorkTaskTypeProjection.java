package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.javatozod.GenerateZodSchema;

import java.util.Map;

@GenerateZodSchema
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
