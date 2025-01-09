package com.futuredyme.Dto.Generic.Secondary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Dto.Generic.Types.WorkTypeDto;


import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO for {@link WorkTask}
 */
@JsonIgnoreProperties(ignoreUnknown = true)

public record WorkTaskDto(Long id,
                          LocalDateTime dueDate,
                          Long serviceProductSeriesSchemaId,
                          String workProjectSeriesSchemaName,
                          WorkTypeDto workTypeDto,
                          LocalDateTime completedDate,
                          String notes) implements Serializable {
    public static WorkTaskDto extract(WorkTask workTask) {
        return new WorkTaskDto(
                workTask.getId(),
                workTask.getDueDate(),
                workTask.getType().getId(),
                workTask.getType().getWorkTypeCategoryName(),
                workTask.getType().convertToDto(),
                workTask.getCompletedDate(),
                workTask.getNotes()

        );
    }

}