package com.futuredyme.Dto.Generic;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link WorkProjectSeriesAssignment}
 */
@GenerateZodSchema
public record WorkProjectSeriesAssignmentDto(
        Long id,
        Long sourceNodeId,
        WorkProjectSeriesDto workProjectSeries,
        Long organizationId
) implements Serializable, DtoWrapper<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> {
    public static WorkProjectSeriesAssignmentDto extract(WorkProjectSeriesAssignment workProjectSeriesAssignment) {
        return new WorkProjectSeriesAssignmentDto(
                workProjectSeriesAssignment.getId(),
                workProjectSeriesAssignment.getSourceNode().getId(),
                workProjectSeriesAssignment.getWorkProjectSeries().convertToDto(),
                workProjectSeriesAssignment.getOrganization().getId()
        );
    }

    @Override
    public WorkProjectSeriesAssignmentDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }
}