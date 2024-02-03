package com.futuredyme.ServiceLayers;

import com.futuredyme.Generic.Data.Roles.ServiceCompetency;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.Generic.Data.Roles.ServiceCompetency}
 */
public record ServiceCompetencyDto(
        Long id,
        Float competencyRating,
        String serviceProductType,
        Integer serviceProductTypeId
) implements Serializable {
    public ServiceCompetencyDto(Long id, Float competencyRating, String serviceProductType, Integer serviceProductTypeId) {
        this.id = id;
        this.competencyRating = competencyRating;
        this.serviceProductType = serviceProductType;
        this.serviceProductTypeId = serviceProductTypeId;
    }

    public ServiceCompetencyDto(ServiceCompetency serviceCompetency) {
        this(
                serviceCompetency.getId(),
                serviceCompetency.getCompetencyRating(),
                serviceCompetency.getServiceProductType().getName(),
                serviceCompetency.getServiceProductType().getId()
        );
    }
}