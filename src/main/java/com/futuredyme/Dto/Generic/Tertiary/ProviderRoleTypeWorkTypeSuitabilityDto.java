package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Dto.Interfaces.TriIntersectionDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTypeSuitability;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Min;

import java.io.Serializable;

/**
 * DTO for {@link ProviderRoleTypeWorkTypeSuitability}
 * Entity A: {@link com.futuredyme.Entities.Party.Party}
 * Entity B: {@link WorkType}
 * Entity C: {@link com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType}
 */

public record ProviderRoleTypeWorkTypeSuitabilityDto(
        Long id,
        @Min(value = 0, message = "Rating must be non-negative")
        Float rating,
        Long partyId,
        Long providerRoleTypeId,
        String providerRoleTypeName,
        Long workTypeId,
        String workTypeCategory,
        @Nullable
        Boolean isDynamic) implements Serializable, LongIdentifiable, DtoWrapper<ProviderRoleTypeWorkTypeSuitability, ProviderRoleTypeWorkTypeSuitabilityDto, Long>, TriIntersectionDto<Long, Long, Long> {
    public ProviderRoleTypeWorkTypeSuitabilityDto(Long id, Float rating, Long partyId, Long providerRoleTypeId, String providerRoleTypeName, Long workTypeId, String workTypeCategory, Boolean isDynamic) {
        this.id = id;
        this.partyId = partyId;
        this.rating = rating;
        this.providerRoleTypeId = providerRoleTypeId;
        this.providerRoleTypeName = providerRoleTypeName;
        this.workTypeCategory = workTypeCategory;
        this.workTypeId = workTypeId;
        this.isDynamic = isDynamic;
    }

    public ProviderRoleTypeWorkTypeSuitabilityDto(ProviderRoleTypeWorkTypeSuitability providerRoleTypeWorkTypeSuitability) {
        this(
                providerRoleTypeWorkTypeSuitability.getId(),
                providerRoleTypeWorkTypeSuitability.getRating(),
                providerRoleTypeWorkTypeSuitability.getParty().getId(),
                providerRoleTypeWorkTypeSuitability.getProviderRoleType().getId(),
                providerRoleTypeWorkTypeSuitability.getProviderRoleType().getName(),
                providerRoleTypeWorkTypeSuitability.getWorkType().getId(),
                providerRoleTypeWorkTypeSuitability.getWorkType().getWorkTypeCategoryName(),
                false);
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public Long getIdEntityA() {
        return partyId();
    }

    @Override
    public Long getIdEntityB() {
        return workTypeId();
    }

    @Override
    public Long getIdEntityC() {
        return providerRoleTypeId();
    }

}