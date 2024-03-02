package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Domain.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.Builder;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.WorkTaskTypeDto;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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
                                         float userToProviderRatio,
                                         String shortCode) implements Serializable {
    public static WorkProjectSeriesSchemaDto extract(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return new WorkProjectSeriesSchemaDto(
                workProjectSeriesSchema.getId(),
                workProjectSeriesSchema.getName(),
                new WorkTaskTypeDto(workProjectSeriesSchema.getWorkTaskType()),
                workProjectSeriesSchema.getDeliveryAllocations().stream().map(DeliveryAllocationDto::extract).toList(),
                workProjectSeriesSchema.getDefaultSchemaBandwidth(),
                workProjectSeriesSchema.getAllocationType().toString(),
                workProjectSeriesSchema.getUserToProviderRatio(),
                workProjectSeriesSchema.getShortCode()
        );
    }

    public static Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> getHydrator(Map<Long, WorkTaskType> workTaskTypeMap) {
        return (WorkProjectSeriesSchemaDto schemaDto) -> {
            List<Integer> deliveryAllocations = schemaDto.convertAllocationToIntegerList();

            return new Builder(workTaskTypeMap.get(schemaDto.workTaskType().getId()))
                    .setAllocationType(AllocationType.valueOf(schemaDto.allocationType()))
                    .setDeliveryAllocation(deliveryAllocations)
                    .setWorkProjectBandwidth(schemaDto.workProjectBandwidth())
                    .setUserToProviderRatio(schemaDto.userToProviderRatio())
                    .build();
        };
    }

    @NotNull
    public List<Integer> convertAllocationToIntegerList() {
        return this.deliveryAllocations.stream()
                .flatMapToInt(deliveryAllocationDto ->
                        IntStream.generate(deliveryAllocationDto::deliveryAllocationSize)
                                .limit(deliveryAllocationDto.count())
                )
                .boxed()
                .collect(Collectors.toCollection(ArrayList::new));
    }
}