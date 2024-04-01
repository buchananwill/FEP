package com.futuredyme.ServiceLayers.Dto.Generic;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link ProviderRoleTypeWorkTaskTypeSuitability}
 */
@GenerateZodSchema
public record ProviderRoleTypeWorkTaskTypeSuitabilityDto(
        Long id,
        Float rating,
        Long partyId,

        String workTaskType,
        Long workTaskTypeId
) implements Serializable, LongIdentifiable, DtoWrapper<ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleTypeWorkTaskTypeSuitabilityDto, Long> {
    public ProviderRoleTypeWorkTaskTypeSuitabilityDto(Long id, Float rating, Long partyId, String workTaskType, Long workTaskTypeId) {
        this.id = id;
        this.rating = rating;
        this.workTaskType = workTaskType;
        this.workTaskTypeId = workTaskTypeId;
        this.partyId = partyId;
    }

    public ProviderRoleTypeWorkTaskTypeSuitabilityDto(ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability) {
        this(
                providerRoleTypeWorkTaskTypeSuitability.getId(),
                providerRoleTypeWorkTaskTypeSuitability.getRating(),
                providerRoleTypeWorkTaskTypeSuitability.getParty().getId(),
                providerRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getName(),
                providerRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getId()
        );
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public ProviderRoleTypeWorkTaskTypeSuitabilityDto unWrapDto() {
        return this;
    }
}