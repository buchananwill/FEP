package com.futuredyme.EntityViews.WorkSchemaNode;

import java.io.Serializable;

/**
 * DTO for {@link WorkProjectSeriesSchemaSummary}
 */
public record WorkProjectSeriesSchemaSummaryDto(String workTypeCategory, String knowledgeDomainName,
                                                String knowledgeLevelName, String allocationList,
                                                Long workProjectSeriesSchemaId) implements Serializable {
}