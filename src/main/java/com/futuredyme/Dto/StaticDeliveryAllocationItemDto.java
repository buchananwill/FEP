package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link StaticDeliveryAllocationItem}
 */
@GenerateZodSchema
public record StaticDeliveryAllocationItemDto(
        Long id,
        UUID cycleSubspanGroupId,
        StaticDeliveryAllocationDto staticDeliveryAllocation
) implements Serializable, DtoWrapper<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto, Long> {
    @Override
    public StaticDeliveryAllocationItemDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }

    public UUID getWorkProjectSeriesSchemaId() {
        return staticDeliveryAllocation().deliveryAllocation().workProjectSeriesSchemaId();
    }
}