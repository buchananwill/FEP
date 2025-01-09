package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTypeCategory;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkTaskTypeNameMapper {
    WorkTypeCategory toEntity(WorkTaskTypeNameDto workTaskTypeNameDto);

    WorkTaskTypeNameDto toDto(WorkTypeCategory workTypeCategory);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    WorkTypeCategory partialUpdate(WorkTaskTypeNameDto workTaskTypeNameDto, @MappingTarget WorkTypeCategory workTypeCategory);
}