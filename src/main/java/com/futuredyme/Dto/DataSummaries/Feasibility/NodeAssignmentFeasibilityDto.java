package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeAssignmentFeasibility;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link NodeAssignmentFeasibility}
 */
@GenerateZodSchema
public final class NodeAssignmentFeasibilityDto implements Serializable, BaseReportItemDto, HasResidual, HasCycleSubspanRequirement, HasCycleSubspanGroupSnapshotList {
    @Serial
    private static final long serialVersionUID = 0L;
    private final Long id;
    private final Integer cycleSubspanRequirement;
    private final int residual;
    private final Long feasibilityReportId;
    private final Long workSchemaNodeAssignmentId;
    private final List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList;
    private final boolean passes;

    /**
     *
     */
    public NodeAssignmentFeasibilityDto(
            Long id,
            Integer cycleSubspanRequirement,
            int residual,
            Long feasibilityReportId,
            Long workSchemaNodeAssignmentId,
            List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList,
            boolean passes
    ) {
        this.id = id;
        this.cycleSubspanRequirement = cycleSubspanRequirement;
        this.residual = residual;
        this.feasibilityReportId = feasibilityReportId;
        this.workSchemaNodeAssignmentId = workSchemaNodeAssignmentId;
        this.cycleSubspanGroupSnapshotDtoList = cycleSubspanGroupSnapshotDtoList;
        this.passes = passes;
    }

    @Override
    public String getItemType() {
        return "assignmentFeasibility";
    }

    @Override
    public Long id() {
        return id;
    }

    @Override
    public Integer cycleSubspanRequirement() {
        return cycleSubspanRequirement;
    }

    @Override
    public int residual() {
        return residual;
    }

    public Long feasibilityReportId() {
        return feasibilityReportId;
    }

    public Long workSchemaNodeAssignmentId() {
        return workSchemaNodeAssignmentId;
    }

    @Override
    public List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList() {
        return cycleSubspanGroupSnapshotDtoList;
    }

    @Override
    public boolean passes() {
        return passes;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (NodeAssignmentFeasibilityDto) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.cycleSubspanRequirement, that.cycleSubspanRequirement) &&
                this.residual == that.residual &&
                Objects.equals(this.feasibilityReportId, that.feasibilityReportId) &&
                Objects.equals(this.workSchemaNodeAssignmentId, that.workSchemaNodeAssignmentId) &&
                Objects.equals(this.cycleSubspanGroupSnapshotDtoList, that.cycleSubspanGroupSnapshotDtoList) &&
                this.passes == that.passes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, cycleSubspanRequirement, residual, feasibilityReportId, workSchemaNodeAssignmentId, cycleSubspanGroupSnapshotDtoList, passes);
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