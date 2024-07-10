package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.FeasibilityReportBaseDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassificationFeasibility;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link TaskTypeClassificationFeasibility}
 */
@GenerateZodSchema
public record TaskTypeClassificationFeasibilityDto (
        Long id,
        Long feasibilityReportId,
        TaskTypeClassificationDto rootTaskTypeClassification,
        List<BandwidthFeasibilityLayerDto> bandwidthFeasibilityLayers,
        boolean passes
) implements Serializable, FeasibilityReportBaseDto {
}