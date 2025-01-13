package com.futuredyme.EntityViews.time;

import com.futuredyme.Dto.Time.Creation.CycleSubspanDefinitionDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CycleSubspanDefinitionMapper {
    @Mapping(source = "zeroIndexedCycleDay", target = "id.zeroIndexedCycleDay")
    @Mapping(source = "startTime", target = "id.startTime")
    CycleSubspanDefinition toEntity(CycleSubspanDefinitionDto cycleSubspanDefinitionDto);

    @InheritInverseConfiguration(name = "toEntity")
    CycleSubspanDefinitionDto toDto(CycleSubspanDefinition cycleSubspanDefinition);

    @InheritConfiguration(name = "toEntity")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    CycleSubspanDefinition partialUpdate(CycleSubspanDefinitionDto cycleSubspanDefinitionDto, @MappingTarget CycleSubspanDefinition cycleSubspanDefinition);
}