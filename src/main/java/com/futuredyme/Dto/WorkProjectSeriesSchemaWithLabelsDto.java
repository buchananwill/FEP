package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema}
 */
public record WorkProjectSeriesSchemaWithLabelsDto(
        Long id,
        String name,
        WorkTaskTypeDto workTaskType,
        float userToProviderRatio) implements Serializable {
}
