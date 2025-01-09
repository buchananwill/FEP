package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;


import java.io.Serializable;

/**
 * DTO for {@link DeliveryAllocation}
 */

public record DeliveryAllocationPostWithWorkTaskTypeDto(
        Long id,
        WorkTypeDto workTaskType,
        Integer count,
        Integer deliveryAllocationSize
) implements Serializable {
}