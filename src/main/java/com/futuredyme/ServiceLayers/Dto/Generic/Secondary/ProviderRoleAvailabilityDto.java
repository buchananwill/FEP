package com.futuredyme.ServiceLayers.Dto.Generic.Secondary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Interfaces.IntersectionDto;
import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Roles.Party.ProviderRoleAvailability;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link ProviderRoleAvailability}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public record ProviderRoleAvailabilityDto(Long id, Long providerRoleId, CycleSubspanDto cycleSubspanDto,
                                          Integer availabilityCode) implements
        Serializable,
        DtoWrapper<ProviderRoleAvailability, ProviderRoleAvailabilityDto, Long>,
        LongIdentifiable,
        IntersectionDto<Long, Long> {
    @Override
    public Long getId() {
        return providerRoleId();
    }

    @Override
    public ProviderRoleAvailabilityDto unWrapDto() {
        return this;
    }

    public static ProviderRoleAvailabilityDto extract(ProviderRoleAvailability providerRoleAvailability) {
        return new ProviderRoleAvailabilityDto(
                providerRoleAvailability.getId(),
                providerRoleAvailability.getProviderRole().getId(),
                CycleSubspanDto.extract(providerRoleAvailability.getCycleSubspan()),
                providerRoleAvailability.getAvailabilityCode().ordinal()
                );
    }

    @Override
    public Long getIdEntityA() {
        return providerRoleId();
    }

    @Override
    public Long getIdEntityB() {
        return cycleSubspanDto().id();
    }
}