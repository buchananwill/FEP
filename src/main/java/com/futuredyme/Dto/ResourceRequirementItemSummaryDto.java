package com.futuredyme.Dto;

import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.ServiceLayers.V2.Services.ResourceRequirementItemSummary}
 */
public record ResourceRequirementItemSummaryDto(Long id, String workTypeCategory,
                                                String knowledgeDomainName,
                                                String knowledgeLevelName,
                                                @Size(max = 255) String providerRoleTypeName,
                                                @Size(max = 255) String assetRoleTypeName) implements Serializable {
}