package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link FeasibilityReport}
 */
@GenerateZodSchema
public record FeasibilityReportFullDto(
        LocalDateTime creationTime,
        Long id,
        List<NodeAssignmentFeasibilityDto> nodeAssignmentFeasibilities,
        List<NodeCycleFeasibilityDto> nodeCycleFeasibilities,
        Long cycleId,
        Integer cycleSubspanCountSnapshot,
        List<TaskTypeClassificationFeasibilityDto> taskTypeClassificationFeasibilities,
        List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList,
        List<TaskTypeClassificationDto> taskTypeClassifications,
        boolean passes
) implements Serializable, FeasibilityReportBaseDto, HasCycleSubspanGroupSnapshotList {
}