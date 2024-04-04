package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link DeliveryAllocation}
 */
@GenerateZodSchema
public record DeliveryAllocationDto(Long id, Integer deliveryAllocationSize,
                                    Integer count) implements Serializable {
    public static DeliveryAllocationDto extract(DeliveryAllocation deliveryAllocation) {
        return new DeliveryAllocationDto(
                deliveryAllocation.getId(),
                deliveryAllocation.getSize(),
                deliveryAllocation.getCount()
        );
    }
}