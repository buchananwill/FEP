package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassificationFeasibility;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link TaskTypeClassificationFeasibility}
 */
public record TaskTypeClassificationFeasibilityDto(
        Long id,
        Long feasibilityReportId,
        TaskTypeClassificationDto rootTaskTypeClassification,
        List<BandwidthFeasibilityLayerDto> bandwidthFeasibilityLayers
) implements Serializable {
}