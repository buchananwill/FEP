package com.futuredyme.EntityViews.time;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CycleSubspanGroupIndexMapper {
    CycleSubspanGroupIndex toEntity(CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto);

    CycleSubspanGroupIndexDto toDto(CycleSubspanGroupIndex cycleSubspanGroupIndex);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    CycleSubspanGroupIndex partialUpdate(CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto, @MappingTarget CycleSubspanGroupIndex cycleSubspanGroupIndex);
}