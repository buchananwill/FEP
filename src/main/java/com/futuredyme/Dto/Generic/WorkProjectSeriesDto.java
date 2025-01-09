package com.futuredyme.Dto.Generic;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesDto;


import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link WorkProjectSeries}
 */

public record WorkProjectSeriesDto(
        UUID id,
        Long scheduleId,
        List<WorkTaskSeriesDto> workTaskSeries,
        Long workProjectSeriesSchemaId,
        Boolean completedStatus,
        WorkTypeDto workType) implements Serializable, DtoWrapper<WorkProjectSeries, WorkProjectSeriesDto, UUID> {
  public static WorkProjectSeriesDto extract(WorkProjectSeries workProjectSeries) {
    return new WorkProjectSeriesDto(
           workProjectSeries.getId(),
           workProjectSeries.getSchedule().getId(),
           workProjectSeries.getWorkTaskSeriesDtoList(),
           workProjectSeries.getWorkProjectSeriesSchema().getId(),
            workProjectSeries.getCompletedStatus(),
            workProjectSeries.getWorkType().convertToDto()
    );
  }

    @Override
  public UUID getId() {
    return id();
  }
}