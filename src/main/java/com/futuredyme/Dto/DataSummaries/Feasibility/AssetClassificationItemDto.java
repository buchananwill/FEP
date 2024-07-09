package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.AssetClassificationItem;

import java.io.Serializable;

/**
 * DTO for {@link AssetClassificationItem}
 */
public record AssetClassificationItemDto(Long id, Long taskTypeClassificationId, Long assetId) implements Serializable {
}