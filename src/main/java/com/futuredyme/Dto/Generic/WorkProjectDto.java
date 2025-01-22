package com.futuredyme.Dto.Generic;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;


import java.io.Serializable;

/**
 * DTO for {@link WorkProject}
 */

public record WorkProjectDto(
        Long id,
        Long scheduleId,
        Long workSchemaId,
        Boolean completedStatus,
        WorkTypeDto workType, Long organizationId) implements Serializable, DtoWrapper<WorkProject, WorkProjectDto, Long> {
  public static WorkProjectDto extract(WorkProject workProject) {
    return new WorkProjectDto(
           workProject.getId(),
           workProject.getSchedule().getId(),
            workProject.getWorkSchema().getId(),
            workProject.getCompletedStatus(),
            workProject.getWorkType().convertToDto(),
            workProject.getOrganization().getId()
    );
  }

    @Override
  public Long getId() {
    return id();
  }
}