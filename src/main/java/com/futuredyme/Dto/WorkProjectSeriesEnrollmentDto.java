package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesEnrollment;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for {@link WorkProjectSeriesEnrollment}
 */
public record WorkProjectSeriesEnrollmentDto(
        Long id,
        Long userRoleId,
        UUID workProjectSeriesId,
        LocalDate fromDate,
        LocalDate thruDate
) implements Serializable, DtoWrapper<WorkProjectSeriesEnrollment, WorkProjectSeriesEnrollmentDto, Long> {
  public static WorkProjectSeriesEnrollmentDto extract(WorkProjectSeriesEnrollment workProjectSeriesEnrollment) {
    return new WorkProjectSeriesEnrollmentDto(
            workProjectSeriesEnrollment.getId(),
            workProjectSeriesEnrollment.getUserRole().getId(),
            workProjectSeriesEnrollment.getWorkProjectSeries().getId(),
            workProjectSeriesEnrollment.getFromDate(),
            workProjectSeriesEnrollment.getThruDate()
    );
  }

  @Override
  public WorkProjectSeriesEnrollmentDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id();
  }
}