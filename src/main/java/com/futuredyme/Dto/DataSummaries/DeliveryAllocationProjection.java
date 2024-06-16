package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record DeliveryAllocationProjection(
        DeliveryAllocationDto deliveryAllocation,
        Double horizontalMultiplier,
        Double verticalMultiplier
) {
}
