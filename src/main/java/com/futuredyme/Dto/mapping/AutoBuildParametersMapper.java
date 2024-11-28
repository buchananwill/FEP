package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.AutoBuildParametersDto;
import com.futuredyme.Entities.Schedule.AutoBuildParameters;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface AutoBuildParametersMapper {
    AutoBuildParameters toEntity(AutoBuildParametersDto autoBuildParametersDto);

    AutoBuildParametersDto toDto(AutoBuildParameters autoBuildParameters);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    AutoBuildParameters partialUpdate(AutoBuildParametersDto autoBuildParametersDto, @MappingTarget AutoBuildParameters autoBuildParameters);
}