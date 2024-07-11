package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.BaseReportItemDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.NestedReportItemReportItem;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeFeasibility;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link TaskTypeFeasibility}
 */
@GenerateZodSchema
public final class TaskTypeFeasibilityDto implements Serializable, BaseReportItemDto, NestedReportItemReportItem<BandwidthFeasibilityLayerDto> {
    @Serial
    private static final long serialVersionUID = 0L;
    private final Long id;
    private final Long feasibilityReportId;
    private final TaskTypeClassificationDto rootTaskTypeClassification;
    private final List<BandwidthFeasibilityLayerDto> children;
    private final boolean passes;

    /**
     *
     */
    public TaskTypeFeasibilityDto(
            Long id,
            Long feasibilityReportId,
            TaskTypeClassificationDto rootTaskTypeClassification,
            List<BandwidthFeasibilityLayerDto> children,
            boolean passes
    ) {
        this.id = id;
        this.feasibilityReportId = feasibilityReportId;
        this.rootTaskTypeClassification = rootTaskTypeClassification;
        this.children = children;
        this.passes = passes;
    }

    @Override
    public String getItemType() {
        return "taskTypeFeasibility";
    }

    @Override
    public Long id() {
        return id;
    }

    public Long feasibilityReportId() {
        return feasibilityReportId;
    }

    public TaskTypeClassificationDto rootTaskTypeClassification() {
        return rootTaskTypeClassification;
    }

    @Override
    public List<BandwidthFeasibilityLayerDto> children() {
        return children;
    }

    @Override
    public boolean passes() {
        return passes;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (TaskTypeFeasibilityDto) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.feasibilityReportId, that.feasibilityReportId) &&
                Objects.equals(this.rootTaskTypeClassification, that.rootTaskTypeClassification) &&
                Objects.equals(this.children, that.children) &&
                this.passes == that.passes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, feasibilityReportId, rootTaskTypeClassification, children, passes);
    }

    @Override
    public String toString() {
        return "TaskTypeFeasibilityDto[" +
                "id=" + id + ", " +
                "feasibilityReportId=" + feasibilityReportId + ", " +
                "rootTaskTypeClassification=" + rootTaskTypeClassification + ", " +
                "children=" + children + ", " +
                "passes=" + passes + ']';
    }

}