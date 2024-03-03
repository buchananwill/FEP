package com.futuredyme.ServiceLayers.Dto.Generic;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTask;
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
                          String serviceProductSeriesSchemaName,
                          WorkTaskTypeDto serviceProductTypeDto,
                          Integer taskLength,
                          Long targetAssetId,
                          String targetAssetName,
                          String targetAssetTypeName,
                          LocalDateTime completedDate,
                          Long customerOrderNumber,
                          String notes) implements Serializable {
    public static WorkTaskDto extract(WorkTask workTask) {
        return new WorkTaskDto(
                workTask.getId(),
                workTask.getEvents().stream().map(EventDto::extract).sorted(Comparator.comparing(EventDto::eventStart)).toList(),
                workTask.getDueDate(),
                workTask.getWorkTaskType().getId(),
                workTask.getWorkTaskType().getName(),
                new WorkTaskTypeDto(workTask.getWorkTaskType()),
                workTask.getWorkTaskType().getDurationInCycleSubspans(),
                workTask.getTargetAsset().getId(),
                workTask.getTargetAsset().getName(),
                workTask.getTargetAsset().getAssetType().getName(),
                workTask.getCompletedDate(),
                workTask.getCustomerOrderNumber(),
                workTask.getNotes()

        );
    }

    /**
     * DTO for {@link com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation}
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