package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Public.Tenancy;
import com.futuredyme.Entities.Public.TenancyDto;
import jakarta.validation.constraints.Max;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface TenancyMapper {

    @Mapping(source = "user.id", target = "userId")
    TenancyDto toDto(Tenancy tenancy);


}