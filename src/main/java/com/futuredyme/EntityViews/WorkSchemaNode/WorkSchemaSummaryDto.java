package com.futuredyme.EntityViews.WorkSchemaNode;

import java.io.Serializable;

/**
 * DTO for {@link WorkSchemaSummary}
 */
public record WorkSchemaSummaryDto(String workTypeCategory, String knowledgeDomainName,
                                                String knowledgeLevelName, String allocationList,
                                                Long workSchemaId) implements Serializable {
}