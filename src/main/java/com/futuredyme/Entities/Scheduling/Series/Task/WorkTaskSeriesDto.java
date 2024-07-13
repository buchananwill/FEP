package com.futuredyme.Entities.Scheduling.Series.Task;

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
        UUID cycleSubSpanGroupId,
        Long providerRoleId,
        List<WorkTaskSeriesUnitDto> workTaskSeriesUnits
) implements Serializable {
}