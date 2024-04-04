package com.futuredyme.ServiceLayers.Dto.Generic.Primary;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Types.WorkTaskTypeDto;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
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
                                         float userToProviderRatio,
                                         String shortCode) implements Serializable {
    public static WorkProjectSeriesSchemaDto extract(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return new WorkProjectSeriesSchemaDto(
                workProjectSeriesSchema.getId(),
                workProjectSeriesSchema.getName(),
                new WorkTaskTypeDto(workProjectSeriesSchema.getWorkTaskType()),
                workProjectSeriesSchema.getDeliveryAllocations().stream().map(DeliveryAllocationDto::extract).toList(),
                workProjectSeriesSchema.getDefaultSchemaBandwidth(),
                workProjectSeriesSchema.getUserToProviderRatio(),
                workProjectSeriesSchema.getShortCode()
        );
    }

    public static Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> getHydrator(Map<Long, WorkTaskType> workTaskTypeMap) {
        return (WorkProjectSeriesSchemaDto schemaDto) -> {
            List<Integer> deliveryAllocations = schemaDto.convertAllocationToIntegerList();

            WorkProjectSeriesSchema schema = new WorkProjectSeriesSchema(workTaskTypeMap.get(schemaDto.workTaskType().getId()));
                    schema.addDeliveryAllocations(deliveryAllocations);
                    schema.setWorkProjectBandwidth(schemaDto.workProjectBandwidth());
                    schema.setUserToProviderRatio(schemaDto.userToProviderRatio());
            return schema;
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