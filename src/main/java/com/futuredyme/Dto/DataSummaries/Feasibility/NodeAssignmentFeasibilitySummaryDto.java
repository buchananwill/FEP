package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.BaseReportItemDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.NestedReportItemReportItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@GenerateZodSchema
public record NodeAssignmentFeasibilitySummaryDto(boolean passes,
                                                  List<NodeAssignmentFeasibilityDto> children) implements Serializable, NestedReportItemReportItem<NodeAssignmentFeasibilityDto>, BaseReportItemDto {

    @Override
    public Long getId() {
        return 0L;
    }

    @Override
    public boolean getPasses() {
        return passes();
    }

    @Override
    public String getItemType() {
        return "assignmentFeasibilitySummary";
    }

    @Override
    public String toString() {
        return "NodeAssignmentFeasibilitySummaryDto[" +
                "passes=" + passes + ", " +
                "children=" + children + ']';
    }

}
