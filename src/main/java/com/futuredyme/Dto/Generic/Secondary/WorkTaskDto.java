package com.futuredyme.Dto.Generic.Secondary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * DTO for {@link WorkTask}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public record WorkTaskDto(Long id,
                          List<EventDto> events,
                          LocalDateTime dueDate,
                          Long serviceProductSeriesSchemaId,
                          String workProjectSeriesSchemaName,
                          WorkTaskTypeDto workTaskTypeDto,
                          Integer taskLength,
                          LocalDateTime completedDate,
                          String notes) implements Serializable {
    public static WorkTaskDto extract(WorkTask workTask) {
        return new WorkTaskDto(
                workTask.getId(),
                workTask.getEvents().stream().map(EventDto::extract).sorted(Comparator.comparing(EventDto::eventStart)).toList(),
                workTask.getDueDate(),
                workTask.getType().getId(),
                workTask.getType().getName(),
                new WorkTaskTypeDto(workTask.getType()),
                workTask.getType().getDurationInCycleSubspans(),
                workTask.getCompletedDate(),
                workTask.getNotes()

        );
    }

    /**
     * DTO for {@link com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation}
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DeliveryAllocationDto(Integer deliveryAllocationSize, Integer count) implements Serializable {
        public static DeliveryAllocationDto extract(DeliveryAllocation deliveryAllocation) {
            return new DeliveryAllocationDto(
                    deliveryAllocation.getSize(),
                    deliveryAllocation.getCount()
            );
        }
    }
}