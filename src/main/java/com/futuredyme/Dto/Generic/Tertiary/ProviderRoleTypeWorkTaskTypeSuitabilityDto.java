package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Dto.Interfaces.TriIntersectionDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Min;
import org.javatozod.GenerateZodSchema;
import org.springframework.validation.annotation.Validated;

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
        @Min(value = 0, message = "Rating must be non-negative")
        Float rating,
        Long partyId,
        Long providerRoleTypeId,
        String providerRoleTypeName,
        Long workTaskTypeId,
        String workTaskTypeName,
        @Nullable
        Boolean isDynamic) implements Serializable, LongIdentifiable, DtoWrapper<ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleTypeWorkTaskTypeSuitabilityDto, Long>, TriIntersectionDto<Long, Long, Long> {
    public ProviderRoleTypeWorkTaskTypeSuitabilityDto(Long id, Float rating, Long partyId, Long providerRoleTypeId, String providerRoleTypeName, Long workTaskTypeId, String workTaskTypeName, Boolean isDynamic) {
        this.id = id;
        this.partyId = partyId;
        this.rating = rating;
        this.providerRoleTypeId = providerRoleTypeId;
        this.providerRoleTypeName = providerRoleTypeName;
        this.workTaskTypeName = workTaskTypeName;
        this.workTaskTypeId = workTaskTypeId;
        this.isDynamic = isDynamic;
    }

    public ProviderRoleTypeWorkTaskTypeSuitabilityDto(ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability) {
        this(
                providerRoleTypeWorkTaskTypeSuitability.getId(),
                providerRoleTypeWorkTaskTypeSuitability.getRating(),
                providerRoleTypeWorkTaskTypeSuitability.getParty().getId(),
                providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType().getId(),
                providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType().getName(),
                providerRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getId(),
                providerRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getName(),
                false);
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

    public static class Builder {
        private Long id;
        private Float rating;
        private Long partyId;
        private Long providerRoleTypeId;
        private String providerRoleTypeName;
        private Long workTaskTypeId;
        private String workTaskTypeName;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder rating(Float rating) {
            this.rating = rating;
            return this;
        }

        public Builder partyId(Long partyId) {
            this.partyId = partyId;
            return this;
        }

        public Builder providerRoleTypeId(Long providerRoleTypeId) {
            this.providerRoleTypeId = providerRoleTypeId;
            return this;
        }

        public Builder providerRoleTypeName(String providerRoleTypeName) {
            this.providerRoleTypeName = providerRoleTypeName;
            return this;
        }

        public Builder workTaskTypeId(Long workTaskTypeId) {
            this.workTaskTypeId = workTaskTypeId;
            return this;
        }

        public Builder workTaskTypeName(String workTaskTypeName) {
            this.workTaskTypeName = workTaskTypeName;
            return this;
        }

        public ProviderRoleTypeWorkTaskTypeSuitabilityDto build() {
            return new ProviderRoleTypeWorkTaskTypeSuitabilityDto(id, rating, partyId, providerRoleTypeId, providerRoleTypeName, workTaskTypeId, workTaskTypeName, false);
        }
    }

}