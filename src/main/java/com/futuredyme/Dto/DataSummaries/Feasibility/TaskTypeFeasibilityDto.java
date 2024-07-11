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
public record TaskTypeFeasibilityDto(Long id, Long feasibilityReportId,
                                     TaskTypeClassificationDto rootTaskTypeClassification,
                                     List<BandwidthFeasibilityLayerDto> children,
                                     boolean passes) implements Serializable, BaseReportItemDto, NestedReportItemReportItem<BandwidthFeasibilityLayerDto> {
    @Serial
    private static final long serialVersionUID = 0L;

    /**
     *
     */
    public TaskTypeFeasibilityDto {
    }

    @Override
    public Long getId() {
        return this.id;
    }

    @Override
    public boolean getPasses() {
        return this.passes;
    }

    @Override
    public String getItemType() {
        return "taskTypeFeasibility";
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