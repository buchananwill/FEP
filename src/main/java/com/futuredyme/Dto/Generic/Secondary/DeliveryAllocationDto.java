package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Optional;
import java.util.UUID;

/**
 * DTO for {@link DeliveryAllocation}
 */
@GenerateZodSchema
public record DeliveryAllocationDto(
        Long id,
        Integer deliveryAllocationSize,

        Integer count,
        UUID workProjectSeriesSchemaId,
        Long workTaskTypeId,
        Integer priority) implements Serializable, DtoWrapper<DeliveryAllocation, DeliveryAllocationDto, Long>, IntersectionDto<UUID, Long> {
    public static DeliveryAllocationDto extract(DeliveryAllocation deliveryAllocation) {
        return new DeliveryAllocationDto(
                deliveryAllocation.getId(),
                deliveryAllocation.getSize(),
                deliveryAllocation.getCount(),
                Optional.ofNullable(deliveryAllocation.getWorkProjectSeriesSchema()).map(WorkProjectSeriesSchema::getId).orElse(null),
                Optional.ofNullable(deliveryAllocation.getWorkTaskType()).map(WorkTaskType::getId).orElse(null),
                deliveryAllocation.getPriority()
        );
    }

    @Override
    public DeliveryAllocationDto unWrapDto() {
        return this;
    }

    @Override
    public UUID getIdEntityA() {
        return workProjectSeriesSchemaId();
    }

    @Override
    public Long getIdEntityB() {
        return workTaskTypeId();
    }

    @Override
    public Long getId() {
        return id();
    }

    public static DeliveryAllocationDto exampleWithSchemaId(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return new DeliveryAllocation.DtoBuilder().setSchema(workProjectSeriesSchema).build();
    }


}