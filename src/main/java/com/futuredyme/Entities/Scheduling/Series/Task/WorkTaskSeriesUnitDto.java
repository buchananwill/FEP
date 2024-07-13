package com.futuredyme.Entities.Scheduling.Series.Task;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskSeriesUnit}
 */
public record WorkTaskSeriesUnitDto(
        Long id,
        Long scheduleId,
        Long cycleSubspanId,
        Long partyId
) implements Serializable {
}