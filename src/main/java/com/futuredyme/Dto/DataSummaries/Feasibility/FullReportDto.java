package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.ReportStatus;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link FeasibilityReport}
 */
@GenerateZodSchema
public record FullReportDto(LocalDateTime creationTime, Long id, List<NestedReportItemReportItem<?>> children,
                            Long cycleId, Integer cycleSubspanCountSnapshot,
                            List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshotDtoList,
                            List<TaskTypeClassificationDto> taskTypeClassifications,
                            boolean passes, String reportStatus) implements Serializable, BaseReportItemDto, HasCycleSubspanGroupSnapshotList, NestedReportItemReportItem<NestedReportItemReportItem<?>> {

    @Override
    public Long getId() {
        return this.id();
    }

    @Override
    public boolean getPasses() {
        return this.passes();
    }

    @Override
    public String getItemType() {
        return "feasibilityFullReport";
    }

    @Override
    public String toString() {
        return "FullReportDto[" +
                "creationTime=" + creationTime + ", " +
                "id=" + id + ", " +
                "children=" + children + ", " +
                "cycleId=" + cycleId + ", " +
                "cycleSubspanCountSnapshot=" + cycleSubspanCountSnapshot + ", " +
                "cycleSubspanGroupSnapshotDtoList=" + cycleSubspanGroupSnapshotDtoList + ", " +
                "taskTypeClassifications=" + taskTypeClassifications + ", " +
                "passes=" + passes + ']';
    }

}