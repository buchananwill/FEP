package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeAssignmentFeasibility;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link NodeAssignmentFeasibility}
 */
@GenerateZodSchema
public record NodeAssignmentFeasibilityDto(Long id, Integer cycleSubspanRequirement, int residual,
                                           Long feasibilityReportId, Long workSchemaNodeAssignmentId,
                                           List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList,
                                           boolean passes) implements Serializable, BaseReportItemDto, HasResidual, HasCycleSubspanRequirement, HasCycleSubspanGroupSnapshotList {
    @Serial
    private static final long serialVersionUID = 0L;

    /**
     *
     */
    public NodeAssignmentFeasibilityDto {
    }

    @Override
    public Long getId() {
        return this.id();
    }

    @Override
    public boolean getPasses() {
        return this.passes();
    }

    @Override
    public String getItemType() {
        return "assignmentFeasibility";
    }

    @Override
    public String toString() {
        return "NodeAssignmentFeasibilityDto[" +
                "id=" + id + ", " +
                "cycleSubspanRequirement=" + cycleSubspanRequirement + ", " +
                "residual=" + residual + ", " +
                "feasibilityReportId=" + feasibilityReportId + ", " +
                "workSchemaNodeAssignmentId=" + workSchemaNodeAssignmentId + ", " +
                "cycleSubspanGroupSnapshotDtoList=" + cycleSubspanGroupSnapshotDtoList + ", " +
                "passes=" + passes + ']';
    }

}