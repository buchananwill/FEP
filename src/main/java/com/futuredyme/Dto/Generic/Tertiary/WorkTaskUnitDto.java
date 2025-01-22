package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskUnit;


import java.io.Serializable;

/**
 * DTO for {@link WorkTaskUnit}
 */

public record WorkTaskUnitDto(
        Long id,
        Long scheduleId,
        Long cycleSubspanId
) implements Serializable {
}