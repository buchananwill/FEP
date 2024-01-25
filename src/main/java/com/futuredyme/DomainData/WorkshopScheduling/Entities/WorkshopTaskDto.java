package com.futuredyme.DomainData.WorkshopScheduling.Entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.GenericData.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ScheduleEventDto;
import com.futuredyme.ServiceProductTypeDto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link WorkshopTask}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WorkshopTaskDto(Long id,
                              List<ScheduleEventDto> scheduleEvents,
                              LocalDateTime dueDate,
                              UUID serviceProductSeriesSchemaId,
                              String serviceProductSeriesSchemaName,
                              ServiceProductTypeDto serviceProductSeriesSchemaServiceProductType,
                              List<DeliveryAllocationDto> serviceProductSeriesSchemaDeliveryAllocations,
                              Integer targetAssetId,
                              String targetAssetName,
                              String targetAssetAssetTypeName,
                              LocalDateTime completedDate,
                              Long customerOrderNumber,
                              String notes) implements Serializable {
    public static WorkshopTaskDto extract(WorkshopTask workshopTask) {
        return new WorkshopTaskDto(
                workshopTask.getId(),
                workshopTask.getScheduleEvents().stream().map(ScheduleEventDto::extract).sorted(Comparator.comparing(ScheduleEventDto::eventStart)).toList(),
                workshopTask.getDueDate(),
                workshopTask.getServiceProductSeriesSchema().getId(),
                workshopTask.getServiceProductSeriesSchema().getName(),
                new ServiceProductTypeDto(workshopTask.getServiceProductSeriesSchema().getServiceProductType()),
                        workshopTask.getServiceProductSeriesSchema().getDeliveryAllocations().stream().map(DeliveryAllocationDto::extract).toList(),
                workshopTask.getTargetAsset().getId(),
                workshopTask.getTargetAsset().getName(),
                workshopTask.getTargetAsset().getAssetType().getName(),
                workshopTask.getCompletedDate(),
                workshopTask.getCustomerOrderNumber(),
                workshopTask.getNotes()

        );
    }

    /**
     * DTO for {@link com.futuredyme.GenericData.ServiceScheduling.Schema.DeliveryAllocation}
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