package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * DTO for {@link WorkProjectSeriesSchema}
 */
@GenerateZodSchema
public record WorkProjectSeriesSchemaDto(UUID id,
                                         String name,
                                         Long workTaskTypeId,
                                         List<DeliveryAllocationDto> deliveryAllocations,
                                         int workProjectBandwidth,
                                         float userToProviderRatio,
                                         String shortCode) implements Serializable, DtoWrapper<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto, UUID>, CollectionDto<DeliveryAllocationDto, Long> {
    public static WorkProjectSeriesSchemaDto extract(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return new WorkProjectSeriesSchemaDto(
                workProjectSeriesSchema.getId(),
                workProjectSeriesSchema.getName(),
                workProjectSeriesSchema.getWorkTaskType().getId(),
                workProjectSeriesSchema.getDeliveryAllocations().stream().map(DeliveryAllocationDto::extract).toList(),
                workProjectSeriesSchema.getDefaultSchemaBandwidth(),
                workProjectSeriesSchema.getUserToProviderRatio(),
                workProjectSeriesSchema.getShortCode()
        );
    }

    public static Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> getHydrator(Map<Long, WorkTaskType> workTaskTypeMap) {
        return (WorkProjectSeriesSchemaDto schemaDto) -> {
            List<Integer> deliveryAllocations = schemaDto.convertAllocationToIntegerList();

            WorkProjectSeriesSchema schema = new WorkProjectSeriesSchema(workTaskTypeMap.get(schemaDto.workTaskTypeId()));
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

    @Override
    public WorkProjectSeriesSchemaDto unWrapDto() {
        return this;
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public List<DeliveryAllocationDto> getItemDtoList() {
        return deliveryAllocations();
    }

    @Override
    public Set<Long> getElementIdSet() {
        Set<Long> longs = new HashSet<>(deliveryAllocations.stream().map(DeliveryAllocationDto::id).toList());
        longs.add(workTaskTypeId());
        return longs;
    }
}