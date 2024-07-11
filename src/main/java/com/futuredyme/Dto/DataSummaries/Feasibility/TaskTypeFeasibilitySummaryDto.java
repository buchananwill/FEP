package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.BaseReportItemDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.NestedReportItemReportItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

@GenerateZodSchema
public final class TaskTypeFeasibilitySummaryDto implements Serializable, NestedReportItemReportItem<TaskTypeFeasibilityDto>, BaseReportItemDto {
    @Serial
    private static final long serialVersionUID = 0L;
    private final boolean passes;
    private final List<TaskTypeFeasibilityDto> children;
    private final long id = 0L;

    public TaskTypeFeasibilitySummaryDto(
            boolean passes,
            List<TaskTypeFeasibilityDto> children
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
        return "taskTypeFeasibilitySummary";
    }

    @Override
    public boolean passes() {
        return passes;
    }

    @Override
    public List<TaskTypeFeasibilityDto> children() {
        return children;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (TaskTypeFeasibilitySummaryDto) obj;
        return this.passes == that.passes &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passes, children);
    }

    @Override
    public String toString() {
        return "TaskTypeFeasibilitySummaryDto[" +
                "passes=" + passes + ", " +
                "children=" + children + ']';
    }

}
