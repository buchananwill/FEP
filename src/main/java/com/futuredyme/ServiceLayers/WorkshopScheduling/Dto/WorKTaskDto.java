package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.Generic.Data.WorkScheduling.Tasks.WorkTask;
import com.futuredyme.ServiceLayers.ServiceProductTypeDto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * DTO for {@link WorkTask}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WorKTaskDto(Long id,
                          List<EventDto> events,
                          LocalDateTime dueDate,
                          Long serviceProductSeriesSchemaId,
                          String serviceProductSeriesSchemaName,
                          ServiceProductTypeDto serviceProductSeriesSchemaServiceProductType,
                          Integer taskLength,
                          Integer targetAssetId,
                          String targetAssetName,
                          String targetAssetAssetTypeName,
                          LocalDateTime completedDate,
                          Long customerOrderNumber,
                          String notes) implements Serializable {
    public static WorKTaskDto extract(WorkTask workTask) {
        return new WorKTaskDto(
                workTask.getId(),
                workTask.getEvents().stream().map(EventDto::extract).sorted(Comparator.comparing(EventDto::eventStart)).toList(),
                workTask.getDueDate(),
                workTask.getWorkTaskType().getId(),
                workTask.getWorkTaskType().getName(),
                new ServiceProductTypeDto(workTask.getWorkTaskType()),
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
     * DTO for {@link com.futuredyme.Generic.Data.ServiceScheduling.Schema.DeliveryAllocation}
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