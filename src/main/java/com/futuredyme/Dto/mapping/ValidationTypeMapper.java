package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.ValidationTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.WorkValidationType;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ValidationTypeMapper {

    ValidationTypeDto toDto(WorkValidationType workValidationType);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    WorkValidationType partialUpdate(ValidationTypeDto validationTypeDto, @MappingTarget WorkValidationType workValidationType);
}