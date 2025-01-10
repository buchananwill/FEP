package com.futuredyme.EntityViews.WorkSchemaNode;

import java.io.Serializable;

/**
 * DTO for {@link WorkSchemaSummary}
 */
public record WorkProjectSeriesSchemaSummaryDto(String workTypeCategory, String knowledgeDomainName,
                                                String knowledgeLevelName, String allocationList,
                                                Long workProjectSeriesSchemaId) implements Serializable {
}