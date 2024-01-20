package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;

import java.io.Serializable;

/**
 * DTO for {@link ProviderAvailability}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProviderAvailabilityDto(Long id, Integer providerRoleId, Integer cycleSubspanId) implements Serializable {
    public static ProviderAvailabilityDto extract(ProviderAvailability providerAvailability) {
        return new ProviderAvailabilityDto(
                providerAvailability.getId(),
                providerAvailability.getProviderRole().getId(),
                providerAvailability.getCycleSubspan().getId()
        );
    }
}