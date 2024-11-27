package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkTaskTypeAreaIndex;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkTaskTypeAreaIndexMapper {
    WorkTaskTypeAreaIndex toEntity(WorkTaskTypeAreaIndexDto workTaskTypeAreaIndexDto);

    WorkTaskTypeAreaIndexDto toDto(WorkTaskTypeAreaIndex workTaskTypeAreaIndex);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    WorkTaskTypeAreaIndex partialUpdate(WorkTaskTypeAreaIndexDto workTaskTypeAreaIndexDto, @MappingTarget WorkTaskTypeAreaIndex workTaskTypeAreaIndex);
}