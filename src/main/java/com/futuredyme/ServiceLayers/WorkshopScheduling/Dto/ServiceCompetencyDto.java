package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Roles.ServiceCompetency;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.Data.Generic.Roles.ServiceCompetency}
 */
@GenerateZodSchema
public record ServiceCompetencyDto(
        Long id,
        Float competencyRating,
        String serviceProductType,
        Long serviceProductTypeId
) implements Serializable {
    public ServiceCompetencyDto(Long id, Float competencyRating, String serviceProductType, Long serviceProductTypeId) {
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