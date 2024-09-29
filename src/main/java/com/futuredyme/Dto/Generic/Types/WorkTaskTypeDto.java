package com.futuredyme.Dto.Generic.Types;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Dto.ValidationTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Dto.Generic.Primary.ColorDto;
import org.javatozod.GenerateZodSchema;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.Optional;

/**
 * DTO for {@link WorkTaskType}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public final class WorkTaskTypeDto implements Serializable, TypeDto<WorkTaskType, WorkTaskTypeDto> {

    private final String name;
    private final Long id;
    @Nullable
    private final KnowledgeDomainDto knowledgeDomain;
    @Nullable
    private final KnowledgeLevelDto knowledgeLevel;
    @Nullable
    private final ValidationTypeDto validationType;

    public WorkTaskTypeDto(
            Long id,
            String name,
            @Nullable KnowledgeDomainDto knowledgeDomainDto,
            @Nullable KnowledgeLevelDto knowledgeLevelDto,
            @Nullable ValidationTypeDto validationTypeDto
    ) {
        this.name = name;
        this.id = id;
        this.knowledgeDomain = knowledgeDomainDto;
        this.knowledgeLevel = knowledgeLevelDto;
        this.validationType = validationTypeDto;
    }

    public static WorkTaskTypeDto extract(WorkTaskType workTaskType) {
        return new WorkTaskTypeDto(
                workTaskType.getId(),
                workTaskType.getName(),
                Optional.ofNullable(workTaskType.getKnowledgeDomain()).map(KnowledgeDomain::convertToDto).orElse(null),
                Optional.ofNullable(workTaskType.getKnowledgeLevel()).map(KnowledgeLevel::convertToDto).orElse(null),
                Optional.ofNullable(workTaskType.getValidationType()).map(ValidationType::convertToDto).orElse(null)
        );
    }

    @Override
    public WorkTaskTypeDto unWrapDto() {
        return this;
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    public @Nullable Long getKnowledgeLevelSeriesId() {
        return Optional.ofNullable(knowledgeLevel).map(KnowledgeLevelDto::getKnowledgeLevelSeriesId).orElse(null);
    }

    @JsonIgnore
    public String getKnowledgeDomainName() {
        return getKnowledgeDomain() != null ? getKnowledgeDomain().getName() : null;
    }

    public @Nullable KnowledgeDomainDto getKnowledgeDomain() {
        return knowledgeDomain;
    }

    @JsonIgnore
    public Long getKnowledgeDomainId() {
        return getKnowledgeDomain() != null ? getKnowledgeDomain().getId() : null;
    }

    @JsonIgnore
    public String getKnowledgeLevelName() {
        return getKnowledgeLevel() != null ? getKnowledgeLevel().getName() : null;
    }

    public @Nullable KnowledgeLevelDto getKnowledgeLevel() {
        return knowledgeLevel;
    }

    @JsonIgnore
    public Integer getKnowledgeLevelLevelOrdinal() {
        return getKnowledgeLevel() != null ? getKnowledgeLevel().getLevelOrdinal() : null;
    }

    @JsonIgnore
    public Long getKnowledgeLevelId() {
        return getKnowledgeLevel() != null ? getKnowledgeLevel().getId() : null;
    }

    @JsonIgnore
    public String getDeliveryValidationTypeName() {
        return getValidationType() != null ? getValidationType().name() : null;
    }

    public @Nullable ValidationTypeDto getValidationType() {
        return validationType;
    }

    @JsonIgnore
    public Long getDeliveryValidationTypeId() {
        return getValidationType() != null ? getValidationType().id() : null;
    }

    // Builder inner class
    public static class Builder {
        private String name;
        private Long id;
        private Long knowledgeLevelSeriesId;
        private String knowledgeDomainName;

        private ColorDto knowledgeDomainColor;
        private ColorDto knowledgeLevelColor;
        private ColorDto workTaskTypeColor;

        public Builder withKnowledgeDomainColor(ColorDto knowledgeDomainColor) {
            this.knowledgeDomainColor = knowledgeDomainColor;
            return this;
        }

        public Builder withKnowledgeLevelColor(ColorDto knowledgeLevelColor) {
            this.knowledgeLevelColor = knowledgeLevelColor;
            return this;
        }

        public Builder withWorkTaskTypeColor(ColorDto workTaskTypeColor) {
            this.workTaskTypeColor = workTaskTypeColor;
            return this;
        }
        private Long knowledgeDomainId;
        private String knowledgeLevelName;
        private Integer knowledgeLevelLevelOrdinal;
        private Long knowledgeLevelId;
        private String deliveryValidationTypeName;
        private Long deliveryValidationTypeId;
        private String shortCode;

        public Builder() {
        }

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withId(Long id) {
            this.id = id;
            return this;
        }

        public Builder withKnowledgeLevelSeriesId(Long knowledgeLevelSeriesId) {
            this.knowledgeLevelSeriesId = knowledgeLevelSeriesId;
            return this;
        }

        public Builder withKnowledgeDomainName(String knowledgeDomainName) {
            this.knowledgeDomainName = knowledgeDomainName;
            return this;
        }

        public Builder withKnowledgeDomainId(Long knowledgeDomainId) {
            this.knowledgeDomainId = knowledgeDomainId;
            return this;
        }

        public Builder withKnowledgeLevelName(String knowledgeLevelName) {
            this.knowledgeLevelName = knowledgeLevelName;
            return this;
        }

        public Builder withKnowledgeLevelLevelOrdinal(Integer knowledgeLevelLevelOrdinal) {
            this.knowledgeLevelLevelOrdinal = knowledgeLevelLevelOrdinal;
            return this;
        }

        public Builder withKnowledgeLevelId(Long knowledgeLevelId) {
            this.knowledgeLevelId = knowledgeLevelId;
            return this;
        }

        public Builder withDeliveryValidationTypeName(String deliveryValidationTypeName) {
            this.deliveryValidationTypeName = deliveryValidationTypeName;
            return this;
        }

        public Builder withDeliveryValidationTypeId(Long deliveryValidationTypeId) {
            this.deliveryValidationTypeId = deliveryValidationTypeId;
            return this;
        }

        public WorkTaskTypeDto build() {
            return new WorkTaskTypeDto(
                    id,
                    name,
                    new KnowledgeDomainDto(
                        knowledgeDomainId,
                        knowledgeDomainName,
                        shortCode,
                        knowledgeDomainColor
                    ),
                    new KnowledgeLevelDto(
                        knowledgeLevelId,
                        knowledgeLevelName,
                        knowledgeLevelLevelOrdinal,
                        knowledgeLevelSeriesId
                    ),
                    new ValidationTypeDto(
                        deliveryValidationTypeId,
                        deliveryValidationTypeName
                    )
            );
        }

        public void setShortCode(String shortCode) {
            this.shortCode = shortCode;
        }
    }


}