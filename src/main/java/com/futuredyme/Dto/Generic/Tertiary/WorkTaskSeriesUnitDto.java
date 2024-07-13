package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskSeriesUnit}
 */
@GenerateZodSchema
public record WorkTaskSeriesUnitDto(
        Long id,
        Long scheduleId,
        Long cycleSubspanId,
        Long partyId
) implements Serializable {
}