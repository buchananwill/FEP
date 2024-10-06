package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.ValidationTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.ValidationType;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ValidationTypeMapper {

    ValidationTypeDto toDto(ValidationType validationType);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    ValidationType partialUpdate(ValidationTypeDto validationTypeDto, @MappingTarget ValidationType validationType);
}