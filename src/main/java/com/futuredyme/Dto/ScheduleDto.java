package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Schedule.Schedule;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link Schedule}
 */

public record ScheduleDto(
        Long id,
        LocalDateTime creationDateTime,
        LocalDateTime fromDate,
        LocalDateTime thruDate,
        Boolean active,
        Long cycleId,
        String status, AutoBuildParametersDto autoBuildParameters, List<CostParameterDto> costParameters) implements Serializable, DtoWrapper<Schedule, ScheduleDto, Long> {
  @Override
  public ScheduleDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id();
  }
}