package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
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
public record FeasibilityReportDto(
        LocalDateTime creationTime,
        Long id,
        Long cycleId,
        Integer cycleSubspanCountSnapshot,
        List<CycleSubspanGroupSnapshotDto> feasibilityReportCsgSnapshots,
        String reportStatus) implements Serializable, DtoWrapper<FeasibilityReport,FeasibilityReportDto, Long > {
    @Override
    public FeasibilityReportDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }
}