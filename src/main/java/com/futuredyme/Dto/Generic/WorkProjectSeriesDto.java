package com.futuredyme.Dto.Generic;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link WorkProjectSeries}
 */
@GenerateZodSchema
public record WorkProjectSeriesDto(
        UUID id,
        Long scheduleId,
        List<WorkTaskSeriesDto> workTaskSeries,
        Long workProjectSeriesSchemaId,
        Boolean completedStatus,
        WorkTaskTypeDto workTaskType) implements Serializable, DtoWrapper<WorkProjectSeries, WorkProjectSeriesDto, UUID> {
  public static WorkProjectSeriesDto extract(WorkProjectSeries workProjectSeries) {
    return new WorkProjectSeriesDto(
           workProjectSeries.getId(),
           workProjectSeries.getSchedule().getId(),
           workProjectSeries.getWorkTaskSeriesDtoList(),
           workProjectSeries.getWorkProjectSeriesSchema().getId(),
            workProjectSeries.getCompletedStatus(),
            workProjectSeries.getWorkTaskType().convertToDto()
    );
  }

  @Override
  public WorkProjectSeriesDto unWrapDto() {
    return this;
  }

  @Override
  public UUID getId() {
    return id();
  }
}