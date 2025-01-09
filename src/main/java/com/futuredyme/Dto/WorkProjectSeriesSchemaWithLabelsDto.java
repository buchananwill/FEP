package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema}
 */
public record WorkProjectSeriesSchemaWithLabelsDto(
        Long id,
        String name,
        WorkTypeDto workTypeDto,
        float userToProviderRatio) implements Serializable {
}
