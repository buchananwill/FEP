package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.*;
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
        Integer cycleSubspanRequirement,
        List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList,
        int residual,
        boolean passes,
        List<NodeCycleFeasibilityDto> children)
        implements Serializable, FeasibilityReportBaseDto, HasResidual, HasCycleSubspanRequirement, Nested<NodeCycleFeasibilityDto>, HasCycleSubspanGroupSnapshotList {
}