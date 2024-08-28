package com.futuredyme.Dto.Generic.Tertiary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;
import org.json.JSONPropertyIgnore;

import java.io.Serializable;

/**
 * DTO for {@link ProviderRoleAvailability}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public record ProviderRoleAvailabilityDto(
        Long id,
        Long providerRoleId,
        Long partyId,
        Long cycleSubspanId,
        Integer availabilityCode
) implements
        Serializable,
        DtoWrapper<ProviderRoleAvailability, ProviderRoleAvailabilityDto, Long>,
        LongIdentifiable,
        IntersectionDto<Long, Long>, RoleAvailabilityDto {
    @Override
    public Integer getAvailabilityCode() {
        return availabilityCode();
    }


    @Override
    public Long getCycleSubspanId() {
        return cycleSubspanId();
    }

    public static ProviderRoleAvailabilityDto extract(ProviderRoleAvailability providerRoleAvailability) {
        return new ProviderRoleAvailabilityDto(
                providerRoleAvailability.getId(),
                providerRoleAvailability.getProviderRole().getId(),
                providerRoleAvailability.getParty().getId(),
                providerRoleAvailability.getCycleSubspan().getId(),
                providerRoleAvailability.getAvailabilityCode().ordinal()
        );
    }

    @Override
    public Long getId() {
        return id();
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
        return cycleSubspanId();
    }

    @Override
    public Long getBaseEntityId() {
        return partyId();
    }

    @Override
    public Long getRoleEntityId() {
        return providerRoleId();
    }

    @Override
    public String getType() {
        return "provider";
    }
}