package com.futuredyme.ServiceLayers.Dto.Generic;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Roles.Party.RoleAvailability;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link RoleAvailability}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public record ProviderAvailabilityDto(Long providerRoleId, CycleSubspanDto cycleSubspanDto,
                                      Integer availabilityCode) implements Serializable {
    public static ProviderAvailabilityDto extract(RoleAvailability roleAvailability) {
        return new ProviderAvailabilityDto(
                roleAvailability.getProviderRole().getId(),
                CycleSubspanDto.extract(roleAvailability.getCycleSubspan()),
                roleAvailability.getAvailabilityCode().ordinal()
                );
    }
}