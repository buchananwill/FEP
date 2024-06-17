package com.futuredyme.Dto.Generic.Tertiary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Optional;

/**
 * DTO for {@link ProviderRoleAvailability}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public record ProviderRoleAvailabilityDto(
        Long id,
        Long providerRoleId,
        Long partyId, CycleSubspanLeanDto cycleSubspanDto,
        Integer availabilityCode
) implements
        Serializable,
        DtoWrapper<ProviderRoleAvailability, ProviderRoleAvailabilityDto, Long>,
        LongIdentifiable,
        IntersectionDto<Long, Long> {
    public static ProviderRoleAvailabilityDto extract(ProviderRoleAvailability providerRoleAvailability) {
        return new ProviderRoleAvailabilityDto(
                providerRoleAvailability.getId(),
                providerRoleAvailability.getProviderRole().getId(),
                providerRoleAvailability.getParty().getId(), CycleSubspanLeanDto.extract(providerRoleAvailability.getCycleSubspan()),
                providerRoleAvailability.getAvailabilityCode().ordinal()
        );
    }

    @Override
    public Long getId() {
        return providerRoleId();
    }

    @Override
    public ProviderRoleAvailabilityDto unWrapDto() {
        return this;
    }

    @Override
    public Long getIdEntityA() {
        return providerRoleId();
    }

    @Override
    public Long getIdEntityB() {
        return Optional.ofNullable(cycleSubspanDto()).map(CycleSubspanLeanDto::id).orElse(null);
    }
}