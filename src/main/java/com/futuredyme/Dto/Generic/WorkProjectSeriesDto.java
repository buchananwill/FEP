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
        Long id,
        Long scheduleId,
        List<WorkTaskSeriesDto> workTaskSeries,
        Long workSchemaId,
        Boolean completedStatus,
        WorkTypeDto workType) implements Serializable, DtoWrapper<WorkProjectSeries, WorkProjectSeriesDto, Long> {
  public static WorkProjectSeriesDto extract(WorkProjectSeries workProjectSeries) {
    return new WorkProjectSeriesDto(
           workProjectSeries.getId(),
           workProjectSeries.getSchedule().getId(),
           workProjectSeries.getWorkTaskSeriesDtoList(),
           workProjectSeries.getWorkSchema().getId(),
            workProjectSeries.getCompletedStatus(),
            workProjectSeries.getWorkType().convertToDto()
    );
  }

    @Override
  public Long getId() {
    return id();
  }
}