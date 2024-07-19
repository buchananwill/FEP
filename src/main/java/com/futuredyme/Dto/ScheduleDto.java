package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Calendar.Schedule;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO for {@link Schedule}
 */
@GenerateZodSchema
public record ScheduleDto(
        Long id,
        LocalDateTime creationDateTime,
        LocalDateTime fromDate,
        LocalDateTime thruDate,
        Boolean active,
        Long cycleId,
        String status) implements Serializable, DtoWrapper<Schedule, ScheduleDto, Long> {
  @Override
  public ScheduleDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id();
  }
}