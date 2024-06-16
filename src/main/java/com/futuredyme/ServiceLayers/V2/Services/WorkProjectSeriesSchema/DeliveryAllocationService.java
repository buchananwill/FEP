package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.DeliveryAllocationRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;

@Service
public class DeliveryAllocationService extends AbstractBaseService<DeliveryAllocation, DeliveryAllocationDto, Long> {

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;
    private final DeliveryAllocationRepository deliveryAllocationRepository;
    public static final int CURRENT_JUDD_TIMETABLE_LENGTH = 58;

    public DeliveryAllocationService(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkProjectSeriesSchemaService workProjectSeriesSchemaService,
                                     DeliveryAllocationRepository deliveryAllocationRepository, WorkTaskTypeService workTaskTypeService) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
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

        Specification<DeliveryAllocation> specWorkTaskTypeId = SpecificationUtils.createSpecification(root -> Optional.ofNullable(root.get("workTaskType")).map(path -> path.get("id")).orElse(null),
                deliveryAllocationDto.workTaskTypeId()
        );
        Specification<DeliveryAllocation> specPriority = SpecificationUtils.createSpecification(root -> root.get("priority"),
                deliveryAllocationDto.priority()
        );
        return specPriority.and(specWorkTaskTypeId).and(specSize).and(specCount).and(specWpssId);
    }


    @Override
    protected Function<DeliveryAllocationDto, DeliveryAllocation> getEntityCreationFunction() {
        return (deliveryAllocationDto -> workProjectSeriesSchemaService.getCollectionElementItemMapper().apply(
                workProjectSeriesSchemaRepository.findById(deliveryAllocationDto.getIdEntityA()).orElseThrow(),
                workProjectSeriesSchemaService.getEntityReferencedRepository().findById(deliveryAllocationDto.getIdEntityB()).orElseThrow()
        ));
    }

    @Override
    protected PatchFromDto<DeliveryAllocation, DeliveryAllocationDto> getPuttingFunction() {
        return ((deliveryAllocation, deliveryAllocationDto) -> {
            workProjectSeriesSchemaService.getMetaDataPatcher().accept(deliveryAllocation, deliveryAllocationDto);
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
}
