package com.futuredyme.Dto.Generic.Types;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Dto.ValidationTypeDto;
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
    private final Long serviceCategoryId;
    @Nullable
    private final String shortCode;
    @Nullable
    private final KnowledgeDomainDto knowledgeDomain;
    @Nullable
    private final KnowledgeLevelDto knowledgeLevel;
    @Nullable
    private final ValidationTypeDto validationType;

    public static WorkTaskTypeDto extract(WorkTaskType workTaskType) {
        return new WorkTaskTypeDto(
                workTaskType.getId(),
                workTaskType.getName(),
                workTaskType.getShortCode(),
                Optional.ofNullable(workTaskType.getServiceCategory()).map(ServiceCategory::getId).orElse(null),
                Optional.ofNullable(workTaskType.getKnowledgeDomain()).map(KnowledgeDomain::convertToDto).orElse(null),
                Optional.ofNullable(workTaskType.getKnowledgeLevel()).map(KnowledgeLevel::convertToDto).orElse(null),
                Optional.ofNullable(workTaskType.getValidationType()).map(ValidationType::convertToDto).orElse(null)
        );
    }

    public WorkTaskTypeDto(
            Long id,
            String name,
            @Nullable String shortCode,
            @Nullable Long serviceCategoryId,
            @Nullable KnowledgeDomainDto knowledgeDomainDto,
            @Nullable KnowledgeLevelDto knowledgeLevelDto,
            @Nullable ValidationTypeDto validationTypeDto
    ) {
        this.name = name;
        this.id = id;
        this.shortCode = shortCode;
        this.serviceCategoryId = serviceCategoryId;
        this.knowledgeDomain = knowledgeDomainDto;
        this.knowledgeLevel = knowledgeLevelDto;
        this.validationType = validationTypeDto;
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

    public @Nullable Long getServiceCategoryId() {
        return serviceCategoryId;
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

    public @Nullable String getShortCode() {
        return shortCode;
    }

    // Builder inner class
    public static class Builder {
        private String name;
        private Long id;
        private Long serviceCategoryId;
        private String knowledgeDomainName;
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

        public Builder withServiceCategoryId(Long serviceCategoryId) {
            this.serviceCategoryId = serviceCategoryId;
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
                    id, name,
                    shortCode, serviceCategoryId,
                    new KnowledgeDomainDto(
                    knowledgeDomainId,
                    serviceCategoryId,
                    null,
                    knowledgeDomainName
                    ),
                    new KnowledgeLevelDto(
                    knowledgeLevelId,
                    knowledgeLevelName,
                    knowledgeLevelLevelOrdinal,
                            serviceCategoryId
                    ),
                    new ValidationTypeDto(
                    deliveryValidationTypeId,
                    deliveryValidationTypeName
                    )
            );
        }
    }


}