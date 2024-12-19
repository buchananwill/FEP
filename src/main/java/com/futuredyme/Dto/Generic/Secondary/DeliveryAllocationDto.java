package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;


import java.io.Serializable;
import java.util.Optional;

/**
 * DTO for {@link DeliveryAllocation}
 */

public record DeliveryAllocationDto(
        Long id,
        Integer deliveryAllocationSize,
        Integer count,
        Long workProjectSeriesSchemaId
) implements Serializable, DtoWrapper<DeliveryAllocation, DeliveryAllocationDto, Long> {
    public static DeliveryAllocationDto extract(DeliveryAllocation deliveryAllocation) {
        return new DeliveryAllocationDto(
                deliveryAllocation.getId(),
                deliveryAllocation.getSize(),
                deliveryAllocation.getCount(),
                Optional.ofNullable(deliveryAllocation.getWorkProjectSeriesSchema()).map(WorkProjectSeriesSchema::getId).orElse(null)
        );
    }


    @Override
    public Long getId() {
        return id();
    }

    public static DeliveryAllocationDto exampleWithSchemaId(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return new DeliveryAllocation.DtoBuilder().setSchema(workProjectSeriesSchema).build();
    }


}