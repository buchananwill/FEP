package com.futuredyme.Dto.Generic.Types;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import org.javatozod.GenerateZodSchema;

import javax.swing.text.html.Option;
import java.io.Serial;
import java.io.Serializable;
import java.util.Optional;

/**
 * DTO for {@link WorkTaskType}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public final class WorkTaskTypeDto implements Serializable, TypeDto<WorkTaskType, WorkTaskTypeDto> {
    @Serial
    private static final long serialVersionUID = 0L;
    private final String name;
    private final Long id;
    private final Long serviceCategoryId;
    private final String knowledgeDomainName;
    private final Long knowledgeDomainId;
    private final String knowledgeLevelName;
    private final Integer knowledgeLevelLevelOrdinal;
    private final Long knowledgeLevelId;
    private final String deliveryValidationTypeName;
    private final Long deliveryValidationTypeId;
    public WorkTaskTypeDto(WorkTaskType workTaskType) {
        this(
                workTaskType.getName(),
                workTaskType.getId(),
                workTaskType.getServiceCategory().getId(),
                workTaskType.getKnowledgeDomain().getName(),
                workTaskType.getKnowledgeDomain().getId(),
                Optional.ofNullable(workTaskType.getKnowledgeLevel()).map(KnowledgeLevel::getName).orElse(""),
                Optional.ofNullable(workTaskType.getKnowledgeLevel()).map(KnowledgeLevel::getLevelOrdinal).orElse(null),
                Optional.ofNullable(workTaskType.getKnowledgeLevel()).map(KnowledgeLevel::getId).orElse(null),
                Optional.ofNullable(workTaskType.getDeliveryValidationType()).map(ValidationType::getName).orElse(null),
                Optional.ofNullable(workTaskType.getDeliveryValidationType()).map(ValidationType::getId).orElse(null)
        );
    }

    public WorkTaskTypeDto(String name, Long id, Long serviceCategoryId, String knowledgeDomainName, Long knowledgeDomainId, String knowledgeLevelName, Integer knowledgeLevelLevelOrdinal, Long knowledgeLevelId, String deliveryValidationTypeName, Long deliveryValidationTypeId) {
        this.name = name;
        this.id = id;
        this.serviceCategoryId = serviceCategoryId;
        this.knowledgeDomainName = knowledgeDomainName;
        this.knowledgeDomainId = knowledgeDomainId;
        this.knowledgeLevelName = knowledgeLevelName;
        this.knowledgeLevelLevelOrdinal = knowledgeLevelLevelOrdinal;
        this.knowledgeLevelId = knowledgeLevelId;
        this.deliveryValidationTypeName = deliveryValidationTypeName;
        this.deliveryValidationTypeId = deliveryValidationTypeId;
    }

    public static WorkTaskTypeDto createDomainNameLevelOrdinalExampleDto(String domainName, Integer levelOrdinal) {
        return new WorkTaskTypeDto(
                null,
                null,
                null,
                domainName,
                null,
                null,
                levelOrdinal,
                null,
                null,
                null
        );
    }

    public static WorkTaskTypeDto createCarouselWorkTaskTypeDto(KnowledgeLevel knowledgeLevel, KnowledgeDomain knowledgeDomain) {
        String name = String.format("%s %s %s", AcademicConstants.CAROUSEL_WORK_TASK_TYPE, knowledgeLevel.getServiceCategory().getKnowledgeLevelDescriptor(), knowledgeLevel.getLevelOrdinal());
        return new WorkTaskTypeDto(
                name,
                null,
                knowledgeLevel.getServiceCategory().getId(),
                knowledgeDomain.getName(),
                knowledgeDomain.getId(),
                knowledgeLevel.getName(),
                knowledgeLevel.getLevelOrdinal(),
                knowledgeLevel.getId(),
                null,
                null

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


    public Long getServiceCategoryId() {
        return serviceCategoryId;
    }

    public String getKnowledgeDomainName() {
        return knowledgeDomainName;
    }

    public Long getKnowledgeDomainId() {
        return knowledgeDomainId;
    }

    public String getKnowledgeLevelName() {
        return knowledgeLevelName;
    }

    public Integer getKnowledgeLevelLevelOrdinal() {
        return knowledgeLevelLevelOrdinal;
    }

    public Long getKnowledgeLevelId() {
        return knowledgeLevelId;
    }

    public String getDeliveryValidationTypeName() {
        return deliveryValidationTypeName;
    }

    public Long getDeliveryValidationTypeId() {
        return deliveryValidationTypeId;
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
                    name,
                    id,
                    serviceCategoryId,
                    knowledgeDomainName,
                    knowledgeDomainId,
                    knowledgeLevelName,
                    knowledgeLevelLevelOrdinal,
                    knowledgeLevelId,
                    deliveryValidationTypeName,
                    deliveryValidationTypeId
            );
        }
    }


}