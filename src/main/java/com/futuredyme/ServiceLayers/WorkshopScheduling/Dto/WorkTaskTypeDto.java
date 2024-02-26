package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link WorkTaskType}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public final class WorkTaskTypeDto implements Serializable, ClosureNodeDto<WorkTaskType> {
    @Serial
    private static final long serialVersionUID = 0L;
    private final String name;
    private final Long id;
    private final String serviceCategoryName;
    private final Integer serviceCategoryId;
    private final String serviceCategoryKnowledgeDomainDescriptor;
    private final String knowledgeDomainName;
    private final Integer knowledgeDomainId;
    private final String serviceCategoryKnowledgeLevelDescriptor;
    private final String knowledgeLevelName;
    private final Integer knowledgeLevelLevelOrdinal;
    private final Integer knowledgeLevelId;
    private final String deliveryValidationTypeName;
    private final Integer deliveryValidationTypeId;

    public WorkTaskTypeDto(String name, Long id, String serviceCategoryName, Integer serviceCategoryId, String serviceCategoryKnowledgeDomainDescriptor, String knowledgeDomainName, Integer knowledgeDomainId, String serviceCategoryKnowledgeLevelDescriptor, String knowledgeLevelName, Integer knowledgeLevelLevelOrdinal, Integer knowledgeLevelId, String deliveryValidationTypeName, Integer deliveryValidationTypeId) {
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
                workTaskType.getKnowledgeLevel().getName(),
                workTaskType.getKnowledgeLevel().getLevelOrdinal(),
                workTaskType.getKnowledgeLevel().getId(),
                workTaskType.getDeliveryValidationType().getName(),
                workTaskType.getDeliveryValidationType().getId()
        );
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

    public Integer getServiceCategoryId() {
        return serviceCategoryId;
    }

    public String getServiceCategoryKnowledgeDomainDescriptor() {
        return serviceCategoryKnowledgeDomainDescriptor;
    }

    public String getKnowledgeDomainName() {
        return knowledgeDomainName;
    }

    public Integer getKnowledgeDomainId() {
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

    public Integer getKnowledgeLevelId() {
        return knowledgeLevelId;
    }

    public String getDeliveryValidationTypeName() {
        return deliveryValidationTypeName;
    }

    public Integer getDeliveryValidationTypeId() {
        return deliveryValidationTypeId;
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
    public int hashCode() {
        return Objects.hash(name, id, serviceCategoryName, serviceCategoryId, serviceCategoryKnowledgeDomainDescriptor, knowledgeDomainName, knowledgeDomainId, serviceCategoryKnowledgeLevelDescriptor, knowledgeLevelName, knowledgeLevelLevelOrdinal, knowledgeLevelId, deliveryValidationTypeName, deliveryValidationTypeId);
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