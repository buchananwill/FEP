package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.DeliveryAllocationRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DeliveryAllocationService extends AbstractBaseService<DeliveryAllocation, DeliveryAllocationDto, Long> {

    private final DeliveryAllocationRepository deliveryAllocationRepository;

    public DeliveryAllocationService(DeliveryAllocationRepository deliveryAllocationRepository) {
        this.deliveryAllocationRepository = deliveryAllocationRepository;
    }

    @Override
    protected Specification<DeliveryAllocation> createSpecFromDto(DeliveryAllocationDto deliveryAllocationDto) {
        Specification<DeliveryAllocation> specWpssId = SpecificationUtils.createSpecification(root -> root.get(WorkProjectSeriesSchema.CAMEL_CASE).get("id"),
                deliveryAllocationDto.workProjectSeriesSchemaId()
        );
        Specification<DeliveryAllocation> specCount = SpecificationUtils.createSpecification(root -> root.get(DeliveryAllocation.ALLOCATION_AREA).get("dimensionX"),
                deliveryAllocationDto.count()
        );
        Specification<DeliveryAllocation> specSize = SpecificationUtils.createSpecification(root -> root.get(DeliveryAllocation.ALLOCATION_AREA).get("dimensionY"),
                deliveryAllocationDto.deliveryAllocationSize()
        );


        return specSize.and(specCount).and(specWpssId);
    }


    @Override
    protected Function<DeliveryAllocationDto, DeliveryAllocation> getEntityCreationFunction() {
        return deliveryAllocationDto ->
                new DeliveryAllocation(deliveryAllocationDto.deliveryAllocationSize(), deliveryAllocationDto.count());

    }

    @Override
    protected PatchFromDto<DeliveryAllocation, DeliveryAllocationDto> getPatchingFunction() {
        return ((deliveryAllocation, deliveryAllocationDto) -> {
            deliveryAllocation.setCount(deliveryAllocationDto.count());
            deliveryAllocation.setSize(deliveryAllocationDto.deliveryAllocationSize());
            return deliveryAllocation;
        });
    }

    @Override
    protected JpaRepository<DeliveryAllocation, Long> getRepository() {
        return deliveryAllocationRepository;
    }

    @Override
    protected JpaSpecificationExecutor<DeliveryAllocation> getSpecificationExecutor() {
        return deliveryAllocationRepository;
    }

    protected void applyUpdate(WorkProjectSeriesSchema workProjectSeriesSchema, Map<Integer, DeliveryAllocationDto> integerDeliveryAllocationDtoMap) {
        Map<Integer, DeliveryAllocation> deliveryAllocationsMap = workProjectSeriesSchema.getDeliveryAllocationsMap();
        Map<Boolean, List<Integer>> trueIsUpdateFalseIsDelete = deliveryAllocationsMap.keySet().stream().collect(Collectors.partitioningBy(integerDeliveryAllocationDtoMap::containsKey));
        Map<Boolean, List<Integer>> trueIsUpdateFalseIsCreate = integerDeliveryAllocationDtoMap.keySet().stream().collect(Collectors.partitioningBy(deliveryAllocationsMap::containsKey));

        Function<Integer, DeliveryAllocation> deliveryAllocationFunction = getReconcileMapsFunction(integerDeliveryAllocationDtoMap, deliveryAllocationsMap);
        List<DeliveryAllocation> patchedAllocations = trueIsUpdateFalseIsCreate.get(true)
                .stream()
                .map(deliveryAllocationFunction)
                .toList();

        List<DeliveryAllocation> createdAllocations = trueIsUpdateFalseIsCreate.get(false)
                .stream()
                .map(integerDeliveryAllocationDtoMap::get)
                .map(workProjectSeriesSchema::addDeliveryAllocation)
                .toList();

        List<DeliveryAllocation> toBeDeleted = trueIsUpdateFalseIsDelete.get(false)
                .stream().map(deliveryAllocationsMap::get)
                .map(workProjectSeriesSchema::removeDeliveryAllocation)
                .toList();
        deliveryAllocationRepository.deleteAll(toBeDeleted);


    }

    private @NotNull Function<Integer, DeliveryAllocation> getReconcileMapsFunction(Map<Integer, DeliveryAllocationDto> integerDeliveryAllocationDtoMap, Map<Integer, DeliveryAllocation> deliveryAllocationsMap) {
        PatchFromDto<DeliveryAllocation, DeliveryAllocationDto> patchingFunction = getPatchingFunction();
        return (Integer size) -> patchingFunction.apply(deliveryAllocationsMap.get(size), integerDeliveryAllocationDtoMap.get(size));
    }
}
