package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.CycleSubspanGroupSnapshotDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link FeasibilityReport}
 */
public record FeasibilityReportDto(
        LocalDateTime creationTime,
        Long id,
        Long cycleId,
        Integer cycleSubspanCountSnapshot,
        List<CycleSubspanGroupSnapshotDto> cycleSubspanGroupSnapshots
) implements Serializable, DtoWrapper<FeasibilityReport,FeasibilityReportDto, Long > {
    @Override
    public FeasibilityReportDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }
}