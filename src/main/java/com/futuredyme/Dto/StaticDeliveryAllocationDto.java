package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocation;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link StaticDeliveryAllocation}
 */
@GenerateZodSchema
public record StaticDeliveryAllocationDto(
        Long id,
        Long cycleId,
        DeliveryAllocationDto deliveryAllocation
) implements Serializable {
}