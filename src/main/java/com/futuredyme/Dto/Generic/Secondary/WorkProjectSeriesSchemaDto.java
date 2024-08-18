package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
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
public record WorkProjectSeriesSchemaDto(
        UUID id,
        String name,
        Long workTaskTypeId,
        Map<Integer, DeliveryAllocationDto> deliveryAllocations,
        int workProjectBandwidth,
        float userToProviderRatio
) implements Serializable, DtoWrapper<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto, UUID>, CollectionDto<DeliveryAllocationDto, Long> {
    public static WorkProjectSeriesSchemaDto extract(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return new WorkProjectSeriesSchemaDto(
                workProjectSeriesSchema.getId(),
                workProjectSeriesSchema.getName(),
                workProjectSeriesSchema.getWorkTaskType().getId(),
                workProjectSeriesSchema.getDeliveryAllocations().stream().map(DeliveryAllocationDto::extract).collect(Collectors.toMap(
                        DeliveryAllocationDto::deliveryAllocationSize,
                        Function.identity()
                )),
                workProjectSeriesSchema.getWorkProjectBandwidth(),
                workProjectSeriesSchema.getUserToProviderRatio()
        );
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
        return new ArrayList<>(deliveryAllocations().values());
    }

    @Override
    public Set<Long> getElementIdSet() {
        Set<Long> longs = new HashSet<>(deliveryAllocations.values().stream().map(DeliveryAllocationDto::workTaskTypeId).toList());
        longs.add(workTaskTypeId());
        return longs;
    }
}