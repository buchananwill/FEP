package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkProjectSeriesProjection;
import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleItemDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.DeliveryAllocationRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesBundleAssignmentRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderItemService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class DeliveryAllocationService extends AbstractBaseService<DeliveryAllocation, DeliveryAllocationDto, Long> {

    private final WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    private final WorkSeriesSchemaBundleService workSeriesSchemaBundleService;

    private final CarouselOrderItemService carouselOrderItemService;
    private final DeliveryAllocationRepository deliveryAllocationRepository;

    public DeliveryAllocationService(WorkSeriesBundleAssignmentService workSeriesBundleAssignmentService, WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkProjectSeriesSchemaService workProjectSeriesSchemaService, WorkSeriesSchemaBundleService workSeriesSchemaBundleService, CarouselOrderItemService carouselOrderItemService,
                                     DeliveryAllocationRepository deliveryAllocationRepository) {
        this.workSeriesBundleAssignmentRepository = workSeriesBundleAssignmentRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.workSeriesSchemaBundleService = workSeriesSchemaBundleService;
        this.carouselOrderItemService = carouselOrderItemService;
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

    @Transactional(readOnly = true)
    public List<WorkProjectSeriesProjection> getWorkSeriesProjectProjections() {
        List<WorkProjectSeriesSchema> all = workProjectSeriesSchemaRepository.findAll();
        return getWorkSeriesProjectProjections(all);
    }

    @Transactional(readOnly = true)
    public List<WorkProjectSeriesProjection> getWorkSeriesProjectProjections(List<WorkProjectSeriesSchema> schemaList) {
        // Path 1: Bundles that are assigned
        Map<WorkProjectSeriesSchema, Map<WorkSeriesBundleItem, List<WorkSeriesBundleAssignment>>> schemaToBundleItemsMap = getSchemaToBundleItemsMap(schemaList);

        // Path 2: Carousel Options that have active assignees.
        Map<WorkProjectSeriesSchema, Map<CarouselOption, List<CarouselOrderItem>>> schemaToCarouselOptionsMap = getSchemaToCarouselOptionsMap(schemaList);

        // Aggregate the schemas.
        Set<WorkProjectSeriesSchema> workProjectSeriesSchemas = new HashSet<>(schemaToBundleItemsMap.keySet());
        workProjectSeriesSchemas.addAll(schemaToCarouselOptionsMap.keySet());

        // Fetch and map the Delivery Allocations
        List<DeliveryAllocationDto> list = workProjectSeriesSchemas.stream()
                .map(DeliveryAllocationDto::exampleWithSchemaId)
                .toList();
        List<DeliveryAllocation> deliveryAllocationList = this.getEntitiesFromDtoExampleList(list);
        Map<WorkProjectSeriesSchema, List<DeliveryAllocation>> schemaToAllocationListMap = deliveryAllocationList.stream().collect(Collectors.groupingBy(DeliveryAllocation::getWorkProjectSeriesSchema));

        // Create the map and combine the two paths.
        List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtos = workProjectSeriesSchemaService.getMapToDtoListFunction().apply(schemaToAllocationListMap);
        Map<UUID, WorkProjectSeriesSchemaDto> uuidWorkProjectSeriesSchemaDtoMap = MappingFunctions.mapIdsToEntities(workProjectSeriesSchemaDtos);
        List<WorkProjectSeriesProjection> workProjectSeriesProjections = new ArrayList<>();

        for (WorkProjectSeriesSchema workProjectSeriesSchema : workProjectSeriesSchemas) {
            Map<WorkSeriesBundleItem, List<WorkSeriesBundleAssignment>> workSeriesBundleItemsOrNull = schemaToBundleItemsMap.get(workProjectSeriesSchema);
            Map<WorkSeriesBundleItemDto, List<Long>> bundleItemDtoToLongList = new HashMap<>();
            Optional.ofNullable(workSeriesBundleItemsOrNull).ifPresent(listMap -> {
                listMap.forEach((key, value) -> {
                    WorkSeriesBundleItemDto workSeriesBundleItemDto = key.convertToDto();
                    List<Long> longList = value.stream().map(WorkSeriesBundleAssignment::getId).toList();
                    bundleItemDtoToLongList.put(workSeriesBundleItemDto, longList);
                });
            });
            Map<CarouselOption, List<CarouselOrderItem>> carouselOptionListMapOrNull = schemaToCarouselOptionsMap.get(workProjectSeriesSchema);
            Map<CarouselOptionDto, List<Long>> carouselOptionDtoToLongList = new HashMap<>();
            Optional.ofNullable(carouselOptionListMapOrNull).ifPresent(listMap -> {
                listMap.forEach((key, value) -> {
                    CarouselOptionDto carouselOptionDto = key.convertToDto();
                    List<Long> longList = value.stream().map(CarouselOrderItem::getId).toList();
                    carouselOptionDtoToLongList.put(carouselOptionDto, longList);
                });
            });
            WorkProjectSeriesProjection workProjectSeriesProjection = WorkProjectSeriesProjection.extract(uuidWorkProjectSeriesSchemaDtoMap.get(workProjectSeriesSchema.getId()), bundleItemDtoToLongList, carouselOptionDtoToLongList);
            workProjectSeriesProjections.add(workProjectSeriesProjection);

        }

        return workProjectSeriesProjections;
    }

    private Map<WorkProjectSeriesSchema, Map<CarouselOption, List<CarouselOrderItem>>> getSchemaToCarouselOptionsMap(List<WorkProjectSeriesSchema> schemaList) {
        List<CarouselOrderItemDto> carouselOrderItemDtos = schemaList.stream().map(schema -> new CarouselOrderItemDto(
                null, null, schema.getId(), null, true, null
        )).toList();
        List<CarouselOrderItem> activeOrderItems = carouselOrderItemService.getEntitiesFromDtoExampleList(carouselOrderItemDtos);
        Map<CarouselOption, List<CarouselOrderItem>> collect = activeOrderItems.stream().filter(CarouselOrderItem::hasAssignedCarousel).collect(Collectors.groupingBy(CarouselOrderItem::getCarouselOption));
        Map<WorkProjectSeriesSchema, List<Map.Entry<CarouselOption, List<CarouselOrderItem>>>> schemaOptionOrderItemListMap = collect.entrySet().stream().collect(Collectors.groupingBy(entry -> entry.getKey().getWorkProjectSeriesSchema()));

        return schemaOptionOrderItemListMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .collect(Collectors.toMap(
                                        Map.Entry::getKey, // The key is the CarouselOption
                                        Map.Entry::getValue, // The value is the List of CarouselOrderItems
                                        (existing, replacement) -> existing // This merge function handles key collision scenarios
                                ))
                ));
    }

    private Map<WorkProjectSeriesSchema, Map<WorkSeriesBundleItem, List<WorkSeriesBundleAssignment>>> getSchemaToBundleItemsMap(List<WorkProjectSeriesSchema> schemaList) {
        List<WorkSeriesBundleAssignment> bundleAssignmentsBundleNotNull = workSeriesBundleAssignmentRepository.findByWorkSeriesSchemaBundleIsNotNull();
        Map<WorkSeriesSchemaBundle, List<WorkSeriesBundleAssignment>> collect = bundleAssignmentsBundleNotNull.stream().collect(Collectors.groupingBy(
                WorkSeriesBundleAssignment::getSeriesSchemaBundle
        ));
        Specification<WorkSeriesBundleItem> bundleItemSpec = workSeriesSchemaBundleService.getCollectionIdItemSpecification(collect.keySet().stream().map(WorkSeriesSchemaBundle::getId).toList());
        Specification<WorkSeriesBundleItem> bundleItemSchemaSpec = WorkSeriesSchemaBundleService.getWorkSeriesBundleItemSchemaIdSpecification(schemaList.stream().map(WorkProjectSeriesSchema::getId).toList());
        List<WorkSeriesBundleItem> workSeriesBundleItems = workSeriesSchemaBundleService.getItemExecutor().findAll(bundleItemSpec.and(bundleItemSchemaSpec));
        Map<WorkProjectSeriesSchema, List<WorkSeriesBundleItem>> seriesSchemaListMap = workSeriesBundleItems.stream().collect(Collectors.groupingBy(WorkSeriesBundleItem::getWorkProjectSeriesSchema));
        return seriesSchemaListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().collect(Collectors.toMap(
                        Function.identity(),
                        (WorkSeriesBundleItem workSeriesBundleItem) -> collect.get(workSeriesBundleItem.getWorkSeriesSchemaBundle())
                ))
        ));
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
