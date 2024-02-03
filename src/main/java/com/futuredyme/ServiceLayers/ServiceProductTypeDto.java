package com.futuredyme.ServiceLayers;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.DeliveryValidationType;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.GenericData.Services.ServiceProductType;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.GenericData.Services.ServiceProductType}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ServiceProductTypeDto(String name,
                                    Integer id,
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
    public ServiceProductTypeDto(String name, Integer id, String serviceCategoryName, Integer serviceCategoryId, String serviceCategoryKnowledgeDomainDescriptor, String knowledgeDomainName, Integer knowledgeDomainId, String serviceCategoryKnowledgeLevelDescriptor, String knowledgeLevelName, Integer knowledgeLevelLevelOrdinal, Integer knowledgeLevelId, String deliveryValidationTypeName, Integer deliveryValidationTypeId) {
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

    public ServiceProductTypeDto(ServiceProductType serviceProductType) {
        this(
                serviceProductType.getName(),
                serviceProductType.getId(),
                serviceProductType.getServiceCategory().getName(),
                serviceProductType.getServiceCategory().getId(),
                serviceProductType.getServiceCategory().getKnowledgeDomainDescriptor(),
                serviceProductType.getKnowledgeDomain().getName(),
                serviceProductType.getKnowledgeDomain().getId(),
                serviceProductType.getServiceCategory().getKnowledgeLevelDescriptor(),
                serviceProductType.getKnowledgeLevel().getName(),
                serviceProductType.getKnowledgeLevel().getLevelOrdinal(),
                serviceProductType.getKnowledgeLevel().getId(),
                serviceProductType.getDeliveryValidationType().getName(),
                serviceProductType.getDeliveryValidationType().getId()
        );
    }
}