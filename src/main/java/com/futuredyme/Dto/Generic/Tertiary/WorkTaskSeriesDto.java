package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;


import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link WorkTaskSeries}
 */

public record WorkTaskSeriesDto(
        Long id,
        Long workTypeId,
        Integer cycleSubSpanGroupSize,
        Long cycleSubspanGroupId,
        List<WorkTaskSeriesUnitDto> workTaskSeriesUnits
) implements Serializable {
}