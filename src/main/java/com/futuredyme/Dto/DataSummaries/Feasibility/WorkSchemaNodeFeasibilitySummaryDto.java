package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.BaseReportItemDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.NestedReportItemReportItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@GenerateZodSchema
public record WorkSchemaNodeFeasibilitySummaryDto(boolean passes,
                                                  List<WorkSchemaNodeFeasibilityDto> children) implements Serializable, NestedReportItemReportItem<WorkSchemaNodeFeasibilityDto>, BaseReportItemDto {
    @Serial
    private static final long serialVersionUID = 0L;

    @Override
    public boolean getPasses() {
        return this.passes();
    }

    @Override
    public String getItemType() {
        return "workSchemaNodeFeasibilitySummary";
    }

    public Long getId() {
        return 0L;
    }

    @Override
    public String toString() {
        return "WorkSchemaNodeFeasibilitySummaryDto[" +
                "passes=" + passes + ", " +
                "children=" + children + ']';
    }

}
