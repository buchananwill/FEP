package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.BandwidthFeasibilityLayer;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link BandwidthFeasibilityLayer}
 */
@GenerateZodSchema
public record BandwidthFeasibilityLayerDto(
        Long id, Long taskTypeClassificationFeasibilityId,
        Integer layerOrdinal,
        List<BandwidthFeasibilityLayerItemDto> bandwidthFeasibilityLayerItems
) implements Serializable {
}