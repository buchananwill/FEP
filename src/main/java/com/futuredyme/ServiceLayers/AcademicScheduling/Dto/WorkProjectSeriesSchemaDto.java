package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.WorkTaskTypeDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link WorkProjectSeriesSchema}
 */
@GenerateZodSchema
public record WorkProjectSeriesSchemaDto(UUID id,
                                         String name,
                                         WorkTaskTypeDto workTaskType,
                                         List<DeliveryAllocationDto> deliveryAllocations,
                                         int workProjectBandwidth,
                                         String allocationType,
                                         float userToProviderRatio
) implements Serializable {
    public static WorkProjectSeriesSchemaDto extract(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return new WorkProjectSeriesSchemaDto(
                workProjectSeriesSchema.getId(),
                workProjectSeriesSchema.getName(),
                new WorkTaskTypeDto(workProjectSeriesSchema.getWorkTaskType()),
                workProjectSeriesSchema.getDeliveryAllocations().stream().map(DeliveryAllocationDto::extract).toList(),
                workProjectSeriesSchema.getDefaultSchemaBandwidth(),
                workProjectSeriesSchema.getAllocationType().toString(),
                workProjectSeriesSchema.getUserToProviderRatio()
        );
    }
}