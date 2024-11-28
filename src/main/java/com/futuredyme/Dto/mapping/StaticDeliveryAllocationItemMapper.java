package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface StaticDeliveryAllocationItemMapper {
    StaticDeliveryAllocationItemDto toDto(StaticDeliveryAllocationItem staticDeliveryAllocationItem);
}