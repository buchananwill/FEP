package com.futuredyme.EntityViews.time;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CycleSubspanIndexMapper {
    CycleSubspanIndexDto toDto(CycleSubspanIndex cycleSubspanIndex);
}