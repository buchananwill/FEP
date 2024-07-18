package com.futuredyme.Entities.Calendar;

import com.futuredyme.Dto.Interfaces.DtoWrapper;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO for {@link Schedule}
 */
public record ScheduleDto(Long id, LocalDateTime creationDateTime, LocalDateTime fromDate, LocalDateTime thruDate,
                          Boolean active, Long cycleId) implements Serializable, DtoWrapper<Schedule, ScheduleDto, Long> {
  @Override
  public ScheduleDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id();
  }
}