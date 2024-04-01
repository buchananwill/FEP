package com.futuredyme.ServiceLayers.Dto.Generic;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Roles.Party.ProviderRoleAvailability;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link ProviderRoleAvailability}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public record ProviderAvailabilityDto(Long providerRoleId, CycleSubspanDto cycleSubspanDto,
                                      Integer availabilityCode) implements Serializable {
    public static ProviderAvailabilityDto extract(ProviderRoleAvailability providerRoleAvailability) {
        return new ProviderAvailabilityDto(
                providerRoleAvailability.getProviderRole().getId(),
                CycleSubspanDto.extract(providerRoleAvailability.getCycleSubspan()),
                providerRoleAvailability.getAvailabilityCode().ordinal()
                );
    }
}