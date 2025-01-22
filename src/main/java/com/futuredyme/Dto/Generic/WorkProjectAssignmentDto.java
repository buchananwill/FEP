package com.futuredyme.Dto.Generic;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectAssignment;


import java.io.Serializable;

/**
 * DTO for {@link WorkProjectAssignment}
 */

public record WorkProjectAssignmentDto(
        Long id,
        Long sourceNodeId,
        WorkProjectDto workProjectSeries,
        Long organizationId
) implements Serializable, DtoWrapper<WorkProjectAssignment, WorkProjectAssignmentDto, Long> {
    public static WorkProjectAssignmentDto extract(WorkProjectAssignment workProjectAssignment) {
        return new WorkProjectAssignmentDto(
                workProjectAssignment.getId(),
                workProjectAssignment.getSourceNode().getId(),
                workProjectAssignment.getWorkProjectSeries().convertToDto(),
                workProjectAssignment.getOrganization().getId()
        );
    }

    @Override
    public Long getId() {
        return id();
    }
}