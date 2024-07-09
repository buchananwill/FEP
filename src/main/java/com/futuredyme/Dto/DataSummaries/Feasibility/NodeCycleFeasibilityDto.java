package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeCycleFeasibility;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link NodeCycleFeasibility}
 */
@GenerateZodSchema
public record NodeCycleFeasibilityDto(
        Long id,
        Long workSchemaNodeId,
        Long feasibilityReportId,
        Integer cycleSubspansRequirement,
        List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList
) implements Serializable {
}