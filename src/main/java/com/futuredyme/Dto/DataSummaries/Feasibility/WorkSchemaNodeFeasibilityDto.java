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
public final class WorkSchemaNodeFeasibilityDto
        implements Serializable, BaseReportItemDto, HasResidual, HasCycleSubspanRequirement, NestedReportItemReportItem<WorkSchemaNodeFeasibilityDto>, HasCycleSubspanGroupSnapshotList {
    @Serial
    private static final long serialVersionUID = 0L;
    private final Long id;
    private final Long workSchemaNodeId;
    private final Long feasibilityReportId;
    private final Integer cycleSubspanRequirement;
    private final List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList;
    private final int residual;
    private final boolean passes;
    private final List<WorkSchemaNodeFeasibilityDto> children;

    /**
     *
     */
    public WorkSchemaNodeFeasibilityDto(
            Long id,
            Long workSchemaNodeId,
            Long feasibilityReportId,
            Integer cycleSubspanRequirement,
            List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList,
            int residual,
            boolean passes,
            List<WorkSchemaNodeFeasibilityDto> children) {
        this.id = id;
        this.workSchemaNodeId = workSchemaNodeId;
        this.feasibilityReportId = feasibilityReportId;
        this.cycleSubspanRequirement = cycleSubspanRequirement;
        this.cycleSubspanGroupSnapshotDtoList = cycleSubspanGroupSnapshotDtoList;
        this.residual = residual;
        this.passes = passes;
        this.children = children;
    }

    @Override
    public String getItemType() {
        return "workSchemaNodeFeasibility";
    }

    @Override
    public Long id() {
        return id;
    }

    public Long workSchemaNodeId() {
        return workSchemaNodeId;
    }

    public Long feasibilityReportId() {
        return feasibilityReportId;
    }

    @Override
    public Integer cycleSubspanRequirement() {
        return cycleSubspanRequirement;
    }

    @Override
    public List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList() {
        return cycleSubspanGroupSnapshotDtoList;
    }

    @Override
    public int residual() {
        return residual;
    }

    @Override
    public boolean passes() {
        return passes;
    }

    @Override
    public List<WorkSchemaNodeFeasibilityDto> children() {
        return children;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (WorkSchemaNodeFeasibilityDto) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.workSchemaNodeId, that.workSchemaNodeId) &&
                Objects.equals(this.feasibilityReportId, that.feasibilityReportId) &&
                Objects.equals(this.cycleSubspanRequirement, that.cycleSubspanRequirement) &&
                Objects.equals(this.cycleSubspanGroupSnapshotDtoList, that.cycleSubspanGroupSnapshotDtoList) &&
                this.residual == that.residual &&
                this.passes == that.passes &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, workSchemaNodeId, feasibilityReportId, cycleSubspanRequirement, cycleSubspanGroupSnapshotDtoList, residual, passes, children);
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