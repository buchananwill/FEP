package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.WorkSchemaNodeFeasibility;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link WorkSchemaNodeFeasibility}
 */
@GenerateZodSchema
public record WorkSchemaNodeFeasibilityDto(Long id, Long workSchemaNodeId, Long feasibilityReportId,
                                           Integer cycleSubspanRequirement,
                                           List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList,
                                           int residual, boolean passes, List<WorkSchemaNodeFeasibilityDto> children)
        implements Serializable, BaseReportItemDto, HasResidual, HasCycleSubspanRequirement, NestedReportItemReportItem<WorkSchemaNodeFeasibilityDto>, HasCycleSubspanGroupSnapshotList {
    @Serial
    private static final long serialVersionUID = 0L;

    /**
     *
     */
    public WorkSchemaNodeFeasibilityDto {
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public boolean getPasses() {
        return passes;
    }

    @Override
    public String getItemType() {
        return "workSchemaNodeFeasibility";
    }

    @Override
    public String toString() {
        return "WorkSchemaNodeFeasibilityDto[" +
                "id=" + id + ", " +
                "workSchemaNodeId=" + workSchemaNodeId + ", " +
                "feasibilityReportId=" + feasibilityReportId + ", " +
                "cycleSubspanRequirement=" + cycleSubspanRequirement + ", " +
                "cycleSubspanGroupSnapshotDtoList=" + cycleSubspanGroupSnapshotDtoList + ", " +
                "residual=" + residual + ", " +
                "passes=" + passes + ", " +
                "children=" + children + ']';
    }

}