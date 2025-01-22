package com.futuredyme.Dto.Generic;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.Dto.Generic.Tertiary.WorkTaskDto;


import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link WorkProject}
 */

public record WorkProjectDto(
        Long id,
        Long scheduleId,
        List<WorkTaskDto> workTasks,
        Long workSchemaId,
        Boolean completedStatus,
        WorkTypeDto workType) implements Serializable, DtoWrapper<WorkProject, WorkProjectDto, Long> {
  public static WorkProjectDto extract(WorkProject workProject) {
    return new WorkProjectDto(
           workProject.getId(),
           workProject.getSchedule().getId(),
           workProject.getWorkTaskDtoList(),
           workProject.getWorkSchema().getId(),
            workProject.getCompletedStatus(),
            workProject.getWorkType().convertToDto()
    );
  }

    @Override
  public Long getId() {
    return id();
  }
}