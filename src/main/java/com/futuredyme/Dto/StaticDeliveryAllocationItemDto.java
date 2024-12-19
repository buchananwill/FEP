package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;


import java.io.Serializable;

/**
 * DTO for {@link StaticDeliveryAllocationItem}
 */

public record StaticDeliveryAllocationItemDto(
        Long id,
        Long cycleSubspanGroupId,
        StaticDeliveryAllocationDto staticDeliveryAllocation
) implements Serializable, DtoWrapper<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto, Long> {

    @Override
    public Long getId() {
        return id();
    }

    public Long getWorkProjectSeriesSchemaId() {
        return staticDeliveryAllocation().deliveryAllocation().workProjectSeriesSchemaId();
    }
}