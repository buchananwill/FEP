package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.time.CycleSubspanGroupView;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CycleSubspanGroupViewMapper {
    CycleSubspanGroupView toEntity(CycleSubspanGroupViewDto cycleSubspanGroupViewDto);

    CycleSubspanGroupViewDto toDto(CycleSubspanGroupView cycleSubspanGroupView);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    CycleSubspanGroupView partialUpdate(CycleSubspanGroupViewDto cycleSubspanGroupViewDto, @MappingTarget CycleSubspanGroupView cycleSubspanGroupView);
}