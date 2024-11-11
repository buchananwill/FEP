package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Public.Tenancy;
import com.futuredyme.Dto.TenancyDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface TenancyMapper {

    TenancyDto toDto(Tenancy tenancy);


}