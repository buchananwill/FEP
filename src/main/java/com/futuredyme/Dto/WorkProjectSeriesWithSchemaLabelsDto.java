package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;

import java.io.Serializable;

/**
 * DTO for {@link WorkProjectSeries}
 */
public record WorkProjectSeriesWithSchemaLabelsDto(
        Long id,
        Long scheduleId,
        boolean completedStatus,
        WorkSchemaWithLabelsDto workSchema,
        WorkTypeDto workType) implements Serializable, LongIdentifiable {
    @Override
    public Long getId() {
        return id();
    }

}