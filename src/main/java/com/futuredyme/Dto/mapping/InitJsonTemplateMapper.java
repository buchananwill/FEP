package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Entities.Init.InitJsonTemplateDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface InitJsonTemplateMapper {
    InitJsonTemplate toEntity(InitJsonTemplateDto initJsonTemplateDto);

    InitJsonTemplateDto toDto(InitJsonTemplate initJsonTemplate);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    InitJsonTemplate partialUpdate(InitJsonTemplateDto initJsonTemplateDto, @MappingTarget InitJsonTemplate initJsonTemplate);
}