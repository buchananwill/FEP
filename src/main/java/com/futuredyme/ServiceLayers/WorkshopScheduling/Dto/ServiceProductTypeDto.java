package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTaskType;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskType}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public record ServiceProductTypeDto(String name,
                                    Long id,
                                    String serviceCategoryName,
                                    Integer serviceCategoryId,
                                    String serviceCategoryKnowledgeDomainDescriptor,
                                    String knowledgeDomainName,
                                    Integer knowledgeDomainId,
                                    String serviceCategoryKnowledgeLevelDescriptor,
                                    String knowledgeLevelName,
                                    Integer knowledgeLevelLevelOrdinal,
                                    Integer knowledgeLevelId,
                                    String deliveryValidationTypeName,
                                    Integer deliveryValidationTypeId) implements Serializable {
    public ServiceProductTypeDto(String name, Long id, String serviceCategoryName, Integer serviceCategoryId, String serviceCategoryKnowledgeDomainDescriptor, String knowledgeDomainName, Integer knowledgeDomainId, String serviceCategoryKnowledgeLevelDescriptor, String knowledgeLevelName, Integer knowledgeLevelLevelOrdinal, Integer knowledgeLevelId, String deliveryValidationTypeName, Integer deliveryValidationTypeId) {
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

    public ServiceProductTypeDto(WorkTaskType workTaskType) {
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
}