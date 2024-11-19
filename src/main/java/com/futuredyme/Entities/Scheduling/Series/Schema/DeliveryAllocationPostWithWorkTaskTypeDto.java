package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;


import java.io.Serializable;

/**
 * DTO for {@link DeliveryAllocation}
 */

public record DeliveryAllocationPostWithWorkTaskTypeDto(
        Long id,
        WorkTaskTypeDto workTaskType,
        Integer count,
        Integer deliveryAllocationSize
) implements Serializable {
}