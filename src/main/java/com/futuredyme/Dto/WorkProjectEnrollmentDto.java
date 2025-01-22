package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectEnrollment;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for {@link WorkProjectEnrollment}
 */
public record WorkProjectEnrollmentDto(
        Long id,
        Long userRoleId,
        Long workProjectId,
        LocalDate fromDate,
        LocalDate thruDate
) implements Serializable, DtoWrapper<WorkProjectEnrollment, WorkProjectEnrollmentDto, Long> {
  public static WorkProjectEnrollmentDto extract(WorkProjectEnrollment workProjectEnrollment) {
    return new WorkProjectEnrollmentDto(
            workProjectEnrollment.getId(),
            workProjectEnrollment.getUserRole().getId(),
            workProjectEnrollment.getWorkProject().getId(),
            workProjectEnrollment.getFromDate(),
            workProjectEnrollment.getThruDate()
    );
  }

    @Override
  public Long getId() {
    return id();
  }
}