package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;


import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link WorkTask}
 */

public record WorkTaskDto(
        Long id,
        Long workTypeId,
        Integer cycleSubSpanGroupSize,
        Long cycleSubspanGroupId,
        List<WorkTaskUnitDto> workTaskUnits
) implements Serializable {
}