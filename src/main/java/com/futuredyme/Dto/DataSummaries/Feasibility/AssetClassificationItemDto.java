package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.AssetClassificationItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link AssetClassificationItem}
 */
@GenerateZodSchema
public record AssetClassificationItemDto(Long id, Long taskTypeClassificationId, Long assetId) implements Serializable {
}