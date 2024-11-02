package com.futuredyme.Dto;

import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.EntityViews.WorkSchemaNode.AutoCarouselGroupOption}
 */
public record AutoCarouselGroupOptionDto(@Size(max = 255) String carouselGroupName,
                                         @Size(max = 255) String taskTypeName,
                                         @Size(max = 255) String knowledgeDomainName,
                                         @Size(max = 255) String knowledgeLevelName,
                                         String allocationList) implements Serializable {
}