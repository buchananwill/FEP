package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategory;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategoryDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkTaskTypeNameMapper {
    WorkTypeCategory toEntity(WorkTypeCategoryDto workTypeCategoryDto);

    WorkTypeCategoryDto toDto(WorkTypeCategory workTypeCategory);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    WorkTypeCategory partialUpdate(WorkTypeCategoryDto workTypeCategoryDto, @MappingTarget WorkTypeCategory workTypeCategory);
}