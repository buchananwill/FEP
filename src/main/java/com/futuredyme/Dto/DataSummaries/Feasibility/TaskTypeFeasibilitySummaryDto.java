package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.BaseReportItemDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.NestedReportItemReportItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

@GenerateZodSchema
public record TaskTypeFeasibilitySummaryDto(boolean passes,
                                            List<TaskTypeFeasibilityDto> children) implements Serializable, NestedReportItemReportItem<TaskTypeFeasibilityDto>, BaseReportItemDto {
    @Serial
    private static final long serialVersionUID = 0L;

    @Override
    public Long getId() {
        return 0L;
    }

    @Override
    public boolean getPasses() {
        return this.passes;
    }

    @Override
    public String getItemType() {
        return "taskTypeFeasibilitySummary";
    }

    @Override
    public String toString() {
        return "TaskTypeFeasibilitySummaryDto[" +
                "passes=" + passes + ", " +
                "children=" + children + ']';
    }

}
