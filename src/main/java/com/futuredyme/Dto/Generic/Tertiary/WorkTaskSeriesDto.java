package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;


import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link WorkTaskSeries}
 */

public record WorkTaskSeriesDto(
        Long id,
        Long workTaskTypeId,
        Integer cycleSubSpanGroupSize,
        Long cycleSubspanGroupId,
        List<WorkTaskSeriesUnitDto> workTaskSeriesUnits
) implements Serializable {
}