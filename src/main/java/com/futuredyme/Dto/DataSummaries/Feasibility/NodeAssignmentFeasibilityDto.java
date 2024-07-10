package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeAssignmentFeasibility;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link NodeAssignmentFeasibility}
 */
@GenerateZodSchema
public record NodeAssignmentFeasibilityDto(
        Long id,
        Integer cycleSubspanRequirement,
        int residual,
        Long feasibilityReportId,
        Long workSchemaNodeAssignmentId,
        List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList,
        boolean passes
) implements Serializable, FeasibilityReportBaseDto, HasResidual, HasCycleSubspanRequirement, HasCycleSubspanGroupSnapshotList {
}