package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;

import java.io.Serializable;

/**
 * DTO for {@link WorkSchema}
 */
public record WorkSchemaWithLabelsDto(
        Long id,
        String name,
        WorkTypeDto workTypeDto,
        float userToProviderRatio) implements Serializable {
}
