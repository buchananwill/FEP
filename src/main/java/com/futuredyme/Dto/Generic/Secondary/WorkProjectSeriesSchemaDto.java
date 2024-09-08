package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * DTO for {@link WorkProjectSeriesSchema}
 */
@GenerateZodSchema
public record WorkProjectSeriesSchemaDto(
        Long id,
        String name,
        Map<Integer, DeliveryAllocationDto> deliveryAllocations,
        int workProjectBandwidth,
        float userToProviderRatio,
        WorkTaskTypeDto workTaskType) implements Serializable, DtoWrapper<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto, Long>, CollectionDto<DeliveryAllocationDto, Long> {
    public static WorkProjectSeriesSchemaDto extract(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return new WorkProjectSeriesSchemaDto(
                workProjectSeriesSchema.getId(),
                workProjectSeriesSchema.getName(),
                workProjectSeriesSchema.getDeliveryAllocations().stream().map(DeliveryAllocationDto::extract).collect(Collectors.toMap(
                        DeliveryAllocationDto::deliveryAllocationSize,
                        Function.identity()
                )),
                workProjectSeriesSchema.getWorkProjectBandwidth(),
                workProjectSeriesSchema.getUserToProviderRatio(),
                workProjectSeriesSchema.getWorkTaskType().convertToDto()
        );
    }

    public Long workTaskTypeId() {
        return Optional.of(workTaskType()).map(WorkTaskTypeDto::getId).orElse(null);
    }

    @Override
    public WorkProjectSeriesSchemaDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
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

    public static class Builder {
        private Long id;
        private String name;
        private Map<Integer, DeliveryAllocationDto> deliveryAllocations;
        private int workProjectBandwidth;
        private float userToProviderRatio;
        private WorkTaskTypeDto workTaskType;


        public Builder withId(Long id) {
            this.id = id;
            return this;
        }

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withDeliveryAllocations(Map<Integer, DeliveryAllocationDto> deliveryAllocations) {
            this.deliveryAllocations = deliveryAllocations;
            return this;
        }

        public Builder withWorkProjectBandwidth(int workProjectBandwidth) {
            this.workProjectBandwidth = workProjectBandwidth;
            return this;
        }

        public Builder withUserToProviderRatio(float userToProviderRatio) {
            this.userToProviderRatio = userToProviderRatio;
            return this;
        }

        public Builder withWorkTaskType(WorkTaskTypeDto workTaskType) {
            this.workTaskType = workTaskType;
            return this;
        }

        public WorkProjectSeriesSchemaDto build() {
            return new WorkProjectSeriesSchemaDto(
                    id,
                    name,
                    deliveryAllocations,
                    workProjectBandwidth,
                    userToProviderRatio,
                    workTaskType
            );
        }
    }

}
