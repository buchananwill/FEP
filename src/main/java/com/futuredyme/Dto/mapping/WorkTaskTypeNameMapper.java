package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeName;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkTaskTypeNameMapper {
    WorkTaskTypeName toEntity(WorkTaskTypeNameDto workTaskTypeNameDto);

    WorkTaskTypeNameDto toDto(WorkTaskTypeName workTaskTypeName);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    WorkTaskTypeName partialUpdate(WorkTaskTypeNameDto workTaskTypeNameDto, @MappingTarget WorkTaskTypeName workTaskTypeName);
}