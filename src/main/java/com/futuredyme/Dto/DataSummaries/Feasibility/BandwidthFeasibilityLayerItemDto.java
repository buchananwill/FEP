package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.BandwidthFeasibilityLayerItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link BandwidthFeasibilityLayerItem}
 */
@GenerateZodSchema
public record BandwidthFeasibilityLayerItemDto(
        Long id, Long bandwidthFeasibilityLayerId,
        Long taskTypeClassificationId
) implements Serializable {
}