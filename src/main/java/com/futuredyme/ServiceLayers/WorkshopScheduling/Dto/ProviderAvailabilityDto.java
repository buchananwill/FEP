package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.GenericData.PhysicalEntities.Roles.AvailabilityCode;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;

import java.io.Serializable;

/**
 * DTO for {@link ProviderAvailability}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProviderAvailabilityDto(Integer providerRoleId, CycleSubspanDto cycleSubspanDto,
                                      Integer availabilityCode) implements Serializable {
    public static ProviderAvailabilityDto extract(ProviderAvailability providerAvailability) {
        return new ProviderAvailabilityDto(
                providerAvailability.getProviderRole().getId(),
                CycleSubspanDto.extract(providerAvailability.getCycleSubspan()),
                providerAvailability.getAvailabilityCode().ordinal()
                );
    }
}