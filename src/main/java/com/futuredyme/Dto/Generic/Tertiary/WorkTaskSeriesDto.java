package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link WorkTaskSeries}
 */
@GenerateZodSchema
public record WorkTaskSeriesDto(
        Long id,
        Long workTaskTypeId,
        Integer cycleSubSpanGroupSize,
        UUID cycleSubSpanGroupId,
        Long providerRoleId,
        List<WorkTaskSeriesUnitDto> workTaskSeriesUnits
) implements Serializable {
}