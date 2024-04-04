package com.futuredyme.ServiceLayers.Dto.Generic.Secondary;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.TriIntersectionDto;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link ProviderRoleTypeWorkTaskTypeSuitability}
 * Entity A: {@link com.futuredyme.Data.Generic.Party.Party}
 * Entity B: {@link com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType}
 * Entity C: {@link com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleType}
 */
@GenerateZodSchema
public record ProviderRoleTypeWorkTaskTypeSuitabilityDto (
        Long id,
        Float rating,
        Long partyId,

        Long providerRoleTypeId,
        String providerRoleTypeName,
        Long workTaskTypeId,
        String workTaskTypeName
) implements Serializable, LongIdentifiable, DtoWrapper<ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleTypeWorkTaskTypeSuitabilityDto, Long>, TriIntersectionDto<Long, Long, Long> {
    public ProviderRoleTypeWorkTaskTypeSuitabilityDto(Long id, Float rating, Long partyId,Long providerRoleTypeId, String providerRoleTypeName,  Long workTaskTypeId, String workTaskTypeName) {
        this.id = id;
        this.partyId = partyId;
        this.rating = rating;
        this.providerRoleTypeId = providerRoleTypeId;
        this.providerRoleTypeName = providerRoleTypeName;
        this.workTaskTypeName = workTaskTypeName;
        this.workTaskTypeId = workTaskTypeId;
    }

    public ProviderRoleTypeWorkTaskTypeSuitabilityDto(ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability) {
        this(
                providerRoleTypeWorkTaskTypeSuitability.getId(),
                providerRoleTypeWorkTaskTypeSuitability.getRating(),
                providerRoleTypeWorkTaskTypeSuitability.getParty().getId(),
                providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType().getId(),
                providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType().getName(),
                providerRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getId(),
                providerRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getName()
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

    @Override
    public Long getIdEntityA() {
        return partyId();
    }

    @Override
    public Long getIdEntityB() {
        return workTaskTypeId();
    }

    @Override
    public Long getIdEntityC() {
        return providerRoleTypeId();
    }
}