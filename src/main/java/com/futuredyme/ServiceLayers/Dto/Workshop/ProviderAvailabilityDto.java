package com.futuredyme.ServiceLayers.Dto.Workshop;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Roles.Party.ProviderAvailability;
import com.futuredyme.ServiceLayers.Dto.Generic.CycleSubspanDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link ProviderAvailability}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public record ProviderAvailabilityDto(Long providerRoleId, CycleSubspanDto cycleSubspanDto,
                                      Integer availabilityCode) implements Serializable {
    public static ProviderAvailabilityDto extract(ProviderAvailability providerAvailability) {
        return new ProviderAvailabilityDto(
                providerAvailability.getProviderRole().getId(),
                CycleSubspanDto.extract(providerAvailability.getCycleSubspan()),
                providerAvailability.getAvailabilityCode().ordinal()
                );
    }
}