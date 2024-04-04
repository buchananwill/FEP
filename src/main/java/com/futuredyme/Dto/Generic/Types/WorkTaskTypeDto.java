package com.futuredyme.Dto.Generic.Types;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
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
    private final String serviceCategoryName;
    private final Long serviceCategoryId;
    private final String serviceCategoryKnowledgeDomainDescriptor;
    private final String knowledgeDomainName;
    private final Long knowledgeDomainId;
    private final String serviceCategoryKnowledgeLevelDescriptor;
    private final String knowledgeLevelName;
    private final Integer knowledgeLevelLevelOrdinal;
    private final Long knowledgeLevelId;
    private final String deliveryValidationTypeName;
    private final Long deliveryValidationTypeId;
    public WorkTaskTypeDto(WorkTaskType workTaskType) {
        this(
                workTaskType.getName(),
                workTaskType.getId(),
                workTaskType.getServiceCategory().getName(),
                workTaskType.getServiceCategory().getId(),
                workTaskType.getServiceCategory().getKnowledgeDomainDescriptor(),
                workTaskType.getKnowledgeDomain().getName(),
                workTaskType.getKnowledgeDomain().getId(),
                workTaskType.getServiceCategory().getKnowledgeLevelDescriptor(),
                Optional.ofNullable(workTaskType.getKnowledgeLevel()).map(KnowledgeLevel::getName).orElse(""),
                Optional.ofNullable(workTaskType.getKnowledgeLevel()).map(KnowledgeLevel::getLevelOrdinal).orElse(null),
                Optional.ofNullable(workTaskType.getKnowledgeLevel()).map(KnowledgeLevel::getId).orElse(null),
                workTaskType.getDeliveryValidationType().getName(),
                workTaskType.getDeliveryValidationType().getId()
        );
    }

    public WorkTaskTypeDto(String name, Long id, String serviceCategoryName, Long serviceCategoryId, String serviceCategoryKnowledgeDomainDescriptor, String knowledgeDomainName, Long knowledgeDomainId, String serviceCategoryKnowledgeLevelDescriptor, String knowledgeLevelName, Integer knowledgeLevelLevelOrdinal, Long knowledgeLevelId, String deliveryValidationTypeName, Long deliveryValidationTypeId) {
        this.name = name;
        this.id = id;
        this.serviceCategoryName = serviceCategoryName;
        this.serviceCategoryId = serviceCategoryId;
        this.serviceCategoryKnowledgeDomainDescriptor = serviceCategoryKnowledgeDomainDescriptor;
        this.knowledgeDomainName = knowledgeDomainName;
        this.knowledgeDomainId = knowledgeDomainId;
        this.serviceCategoryKnowledgeLevelDescriptor = serviceCategoryKnowledgeLevelDescriptor;
        this.knowledgeLevelName = knowledgeLevelName;
        this.knowledgeLevelLevelOrdinal = knowledgeLevelLevelOrdinal;
        this.knowledgeLevelId = knowledgeLevelId;
        this.deliveryValidationTypeName = deliveryValidationTypeName;
        this.deliveryValidationTypeId = deliveryValidationTypeId;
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

    public String getSrviceCategoryName() {
        return serviceCategoryName;
    }

    public Long getServiceCategoryId() {
        return serviceCategoryId;
    }

    public String getServiceCategoryKnowledgeDomainDescriptor() {
        return serviceCategoryKnowledgeDomainDescriptor;
    }

    public String getKnowledgeDomainName() {
        return knowledgeDomainName;
    }

    public Long getKnowledgeDomainId() {
        return knowledgeDomainId;
    }

    public String getServiceCategoryKnowledgeLevelDescriptor() {
        return serviceCategoryKnowledgeLevelDescriptor;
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

    @Override
    public int hashCode() {
        return Objects.hash(name, id, serviceCategoryName, serviceCategoryId, serviceCategoryKnowledgeDomainDescriptor, knowledgeDomainName, knowledgeDomainId, serviceCategoryKnowledgeLevelDescriptor, knowledgeLevelName, knowledgeLevelLevelOrdinal, knowledgeLevelId, deliveryValidationTypeName, deliveryValidationTypeId);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (WorkTaskTypeDto) obj;
        return Objects.equals(this.name, that.name) &&
                Objects.equals(this.id, that.id) &&
                Objects.equals(this.serviceCategoryName, that.serviceCategoryName) &&
                Objects.equals(this.serviceCategoryId, that.serviceCategoryId) &&
                Objects.equals(this.serviceCategoryKnowledgeDomainDescriptor, that.serviceCategoryKnowledgeDomainDescriptor) &&
                Objects.equals(this.knowledgeDomainName, that.knowledgeDomainName) &&
                Objects.equals(this.knowledgeDomainId, that.knowledgeDomainId) &&
                Objects.equals(this.serviceCategoryKnowledgeLevelDescriptor, that.serviceCategoryKnowledgeLevelDescriptor) &&
                Objects.equals(this.knowledgeLevelName, that.knowledgeLevelName) &&
                Objects.equals(this.knowledgeLevelLevelOrdinal, that.knowledgeLevelLevelOrdinal) &&
                Objects.equals(this.knowledgeLevelId, that.knowledgeLevelId) &&
                Objects.equals(this.deliveryValidationTypeName, that.deliveryValidationTypeName) &&
                Objects.equals(this.deliveryValidationTypeId, that.deliveryValidationTypeId);
    }

    @Override
    public String toString() {
        return "WorkTaskTypeDto[" +
                "name=" + name + ", " +
                "getId=" + id + ", " +
                "serviceCategoryName=" + serviceCategoryName + ", " +
                "serviceCategoryId=" + serviceCategoryId + ", " +
                "serviceCategoryKnowledgeDomainDescriptor=" + serviceCategoryKnowledgeDomainDescriptor + ", " +
                "knowledgeDomainName=" + knowledgeDomainName + ", " +
                "knowledgeDomainId=" + knowledgeDomainId + ", " +
                "serviceCategoryKnowledgeLevelDescriptor=" + serviceCategoryKnowledgeLevelDescriptor + ", " +
                "knowledgeLevelName=" + knowledgeLevelName + ", " +
                "knowledgeLevelLevelOrdinal=" + knowledgeLevelLevelOrdinal + ", " +
                "knowledgeLevelId=" + knowledgeLevelId + ", " +
                "deliveryValidationTypeName=" + deliveryValidationTypeName + ", " +
                "deliveryValidationTypeId=" + deliveryValidationTypeId + ']';
    }


}