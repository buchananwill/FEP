package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link DeliveryAllocation}
 */
@GenerateZodSchema
public record DeliveryAllocationDto(Integer id, Integer deliveryAllocationSize,
                                    Integer count) implements Serializable {
    public static DeliveryAllocationDto extract(DeliveryAllocation deliveryAllocation) {
        return new DeliveryAllocationDto(
                deliveryAllocation.getId(),
                deliveryAllocation.getSize(),
                deliveryAllocation.getCount()
        );
    }
}