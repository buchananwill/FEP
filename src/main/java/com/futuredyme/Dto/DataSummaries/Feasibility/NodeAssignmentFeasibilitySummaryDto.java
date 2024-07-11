package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.BaseReportItemDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.NestedReportItemReportItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

@GenerateZodSchema
public final class NodeAssignmentFeasibilitySummaryDto implements Serializable, NestedReportItemReportItem<NodeAssignmentFeasibilityDto>, BaseReportItemDto {
    @Serial
    private static final long serialVersionUID = 0L;
    private final boolean passes;
    private final List<NodeAssignmentFeasibilityDto> children;
    private final long id = 0L;

    public NodeAssignmentFeasibilitySummaryDto(
            boolean passes,
            List<NodeAssignmentFeasibilityDto> children
    ) {
        this.passes = passes;
        this.children = children;
    }

    @Override
    public Long id() {
        return id;
    }

    @Override
    public String getItemType() {
        return "nodeAssignmentSummary";
    }

    @Override
    public boolean passes() {
        return passes;
    }

    @Override
    public List<NodeAssignmentFeasibilityDto> children() {
        return children;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (NodeAssignmentFeasibilitySummaryDto) obj;
        return this.passes == that.passes &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passes, children);
    }

    @Override
    public String toString() {
        return "NodeAssignmentFeasibilitySummaryDto[" +
                "passes=" + passes + ", " +
                "children=" + children + ']';
    }

}
