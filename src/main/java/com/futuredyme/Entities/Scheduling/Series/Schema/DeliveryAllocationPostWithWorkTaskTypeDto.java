package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link DeliveryAllocation}
 */
@GenerateZodSchema
public record DeliveryAllocationPostWithWorkTaskTypeDto(
        Long id,
        WorkTaskTypeDto workTaskType,
        Integer count,
        Integer deliveryAllocationSize
) implements Serializable {
}