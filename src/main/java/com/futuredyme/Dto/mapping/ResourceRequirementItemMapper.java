package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Dto.ResourceRequirementItemDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ResourceRequirementItemMapper {

    @Mapping(target = "workTaskTypeId", source = "workTaskType.id")
    ResourceRequirementItemDto toDto(ResourceRequirementItem resourceRequirementItem);

//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
//    ResourceRequirementItem partialUpdate(ResourceRequirementItemDto resourceRequirementItemDto, @MappingTarget ResourceRequirementItem resourceRequirementItem);
}