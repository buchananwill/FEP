package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Entities.Public.Tenancy;
import com.futuredyme.Dto.TenancyDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface TenancyMapper {

    @Mapping(source = "initJsonTemplateBaseline", target = "initJsonTemplateBaseline", qualifiedByName = "mapToId")
    TenancyDto toDto(Tenancy tenancy);

    @Named("mapToId")
    default Long mapToId(InitJsonTemplate initJsonTemplate) {
        return initJsonTemplate != null ? initJsonTemplate.getId() : null;
    }

}