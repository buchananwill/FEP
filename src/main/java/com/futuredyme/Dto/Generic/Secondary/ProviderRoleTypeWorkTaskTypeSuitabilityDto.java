package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Dto.Interfaces.TriIntersectionDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link ProviderRoleTypeWorkTaskTypeSuitability}
 * Entity A: {@link com.futuredyme.Entities.Party.Party}
 * Entity B: {@link com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType}
 * Entity C: {@link com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType}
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