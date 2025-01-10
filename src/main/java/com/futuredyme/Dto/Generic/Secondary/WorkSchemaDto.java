package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;


import java.io.Serializable;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * DTO for {@link WorkSchema}
 */

public record WorkSchemaDto(
        Long id,
        String name,
        Map<Integer, DeliveryAllocationDto> deliveryAllocations,
        float userToProviderRatio,
        WorkTypeDto workTypeDto) implements Serializable, DtoWrapper<WorkSchema, WorkSchemaDto, Long>, CollectionDto<DeliveryAllocationDto, Long> {
    public static WorkSchemaDto extract(WorkSchema workSchema) {
        return new WorkSchemaDto(
                workSchema.getId(),
                workSchema.getName(),
                workSchema.getDeliveryAllocations().stream().map(DeliveryAllocationDto::extract).collect(Collectors.toMap(
                        DeliveryAllocationDto::deliveryAllocationSize,
                        Function.identity()
                )),
                workSchema.getUserToProviderRatio(),
                workSchema.getWorkType().convertToDto()
        );
    }

    public Long workTypeId() {
        return Optional.of(workTypeDto()).map(WorkTypeDto::getId).orElse(null);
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
        return workTypeId() == null ? new HashSet<>() : Set.of(workTypeId());

    }

    public static class Builder {
        private Long id;
        private String name;
        private Map<Integer, DeliveryAllocationDto> deliveryAllocations;
        private int workProjectBandwidth;
        private float userToProviderRatio;
        private WorkTypeDto workType;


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

        public Builder withWorkType(WorkTypeDto workType) {
            this.workType = workType;
            return this;
        }

        public WorkSchemaDto build() {
            return new WorkSchemaDto(
                    id,
                    name,
                    deliveryAllocations,
                    userToProviderRatio,
                    workType
            );
        }
    }

}
