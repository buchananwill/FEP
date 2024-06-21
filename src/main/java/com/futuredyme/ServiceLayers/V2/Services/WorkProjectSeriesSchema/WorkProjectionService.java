package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.DataSummaries.DeliveryAllocationProjection;
import com.futuredyme.Dto.DataSummaries.KnowledgeDomainWorkProjection;
import com.futuredyme.Dto.DataSummaries.WorkProjectSeriesProjection;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleItemDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesBundleAssignmentRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderItemService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * TODO Needs big redesign to leverage the WorkSchemaNode architecture.
 * */
@Service
public class WorkProjectionService {

    private final DeliveryAllocationService deliveryAllocationService;

    public static final int CURRENT_JUDD_TIMETABLE_LENGTH = 58;
    private final WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository;

    private final WorkSeriesSchemaBundleService workSeriesSchemaBundleService;

    private final CarouselOrderItemService carouselOrderItemService;
    private final WorkTaskTypeService workTaskTypeService;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    public WorkProjectionService(DeliveryAllocationService deliveryAllocationService, WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository, WorkSeriesSchemaBundleService workSeriesSchemaBundleService, CarouselOrderItemService carouselOrderItemService, WorkTaskTypeService workTaskTypeService, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkProjectSeriesSchemaService workProjectSeriesSchemaService) {
        this.deliveryAllocationService = deliveryAllocationService;
        this.workSeriesBundleAssignmentRepository = workSeriesBundleAssignmentRepository;
        this.workSeriesSchemaBundleService = workSeriesSchemaBundleService;
        this.carouselOrderItemService = carouselOrderItemService;
        this.workTaskTypeService = workTaskTypeService;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
    }

    @Transactional(readOnly = true)
    public List<WorkProjectSeriesProjection> getWorkSeriesProjectProjections() {
        List<WorkProjectSeriesSchema> all = workProjectSeriesSchemaRepository.findAll();
        return getWorkSeriesProjectProjections(all);
    }

    @Transactional(readOnly = true)
    public List<WorkProjectSeriesProjection> getWorkSeriesProjectProjections(List<WorkProjectSeriesSchema> schemaList) {
        // Path 1: Bundles that are assigned
        Map<WorkProjectSeriesSchema, Map<WorkSeriesBundleItem, List<WorkSchemaNodeAssignment>>> schemaToBundleItemsMap = getSchemaToBundleItemsMap(schemaList);

        // Path 2: Carousel Options that have active assignees.
        Map<WorkProjectSeriesSchema, Map<CarouselOption, List<CarouselOrderItem>>> schemaToCarouselOptionsMap = getSchemaToCarouselOptionsMap(schemaList);

        // Aggregate the schemas.
        Set<WorkProjectSeriesSchema> workProjectSeriesSchemas = new HashSet<>(schemaToBundleItemsMap.keySet());
        workProjectSeriesSchemas.addAll(schemaToCarouselOptionsMap.keySet());

        // Fetch and map the Delivery Allocations
        List<DeliveryAllocationDto> list = workProjectSeriesSchemas.stream()
                .map(DeliveryAllocationDto::exampleWithSchemaId)
                .toList();
        List<DeliveryAllocation> deliveryAllocationList = deliveryAllocationService.getEntitiesFromDtoExampleList(list);
        Map<WorkProjectSeriesSchema, List<DeliveryAllocation>> schemaToAllocationListMap = deliveryAllocationList.stream().collect(Collectors.groupingBy(DeliveryAllocation::getWorkProjectSeriesSchema));

        // Create the map and combine the two paths.
        List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtos = workProjectSeriesSchemaService.getMapToDtoListFunction().apply(schemaToAllocationListMap);
        Map<UUID, WorkProjectSeriesSchemaDto> uuidWorkProjectSeriesSchemaDtoMap = MappingFunctions.mapIdsToEntities(workProjectSeriesSchemaDtos);
        List<WorkProjectSeriesProjection> workProjectSeriesProjections = new ArrayList<>();

        for (WorkProjectSeriesSchema workProjectSeriesSchema : workProjectSeriesSchemas) {
            Map<WorkSeriesBundleItem, List<WorkSchemaNodeAssignment>> workSeriesBundleItemsOrNull = schemaToBundleItemsMap.get(workProjectSeriesSchema);
            Map<WorkSeriesBundleItemDto, List<Long>> bundleItemDtoToLongList = new HashMap<>();
            Optional.ofNullable(workSeriesBundleItemsOrNull).ifPresent(listMap -> {
                listMap.forEach((key, value) -> {
                    WorkSeriesBundleItemDto workSeriesBundleItemDto = key.convertToDto();
                    List<Long> longList = value.stream().map(WorkSchemaNodeAssignment::getId).toList();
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

    @Transactional(readOnly = true)
    public List<KnowledgeDomainWorkProjection> getKnowledgeDomainWorkProjections() {
        List<WorkProjectSeriesProjection> projections = getWorkSeriesProjectProjections();

        Map<WorkTaskType, List<DeliveryAllocationProjection>> workTaskTypeListMap = getWorkTaskTypeListMap(projections);

        Map<KnowledgeDomainDto, Double> knowledgeDomainTotals = new HashMap<>();
        for (Map.Entry<WorkTaskType, List<DeliveryAllocationProjection>> entry : workTaskTypeListMap.entrySet()) {
            KnowledgeDomainDto domainName = entry.getKey().getKnowledgeDomain().convertToDto();
            double total = entry.getValue().stream()
                    .mapToDouble(this::flattenDevAlToSum)
                    .sum();
            knowledgeDomainTotals.merge(domainName, total, Double::sum);
        }

        return knowledgeDomainTotals.entrySet().stream()
                .map(entry -> new KnowledgeDomainWorkProjection(entry.getKey(), entry.getValue(), entry.getValue() / CURRENT_JUDD_TIMETABLE_LENGTH))
                .collect(Collectors.toList());
    }

    public @NotNull Map<WorkTaskType, List<DeliveryAllocationProjection>> getWorkTaskTypeListMap(List<WorkProjectSeriesProjection> projections) {
        Map<Long, List<DeliveryAllocationProjection>> allocationProjectionMap = projections.stream()
                .flatMap(projection -> projection.workProjectSeriesSchema().deliveryAllocations().stream()
                        .map(devAl -> new DeliveryAllocationProjection(
                                devAl,
                                (double) projection.getMultiplier(),
                                (double) projection.workProjectSeriesSchema().workProjectBandwidth()
                        )))
                .collect(Collectors.groupingBy(deliveryAllocationProjection -> deliveryAllocationProjection.deliveryAllocation().workTaskTypeId()));

        List<WorkTaskType> workTaskTypes = workTaskTypeService.getEntitiesByIdList(new ArrayList<>(allocationProjectionMap.keySet()));

        Map<Long, WorkTaskType> longWorkTaskTypeMap = MappingFunctions.mapIdsToEntities(workTaskTypes);

        return MappingFunctions.joinMapsOnCommonKey(longWorkTaskTypeMap, allocationProjectionMap);
    }

    public double flattenDevAlToSum(DeliveryAllocationProjection projection) {
        return projection.horizontalMultiplier() * projection.deliveryAllocation().count() *
                projection.deliveryAllocation().deliveryAllocationSize() * projection.verticalMultiplier();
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

    private Map<WorkProjectSeriesSchema, Map<WorkSeriesBundleItem, List<WorkSchemaNodeAssignment>>> getSchemaToBundleItemsMap(List<WorkProjectSeriesSchema> schemaList) {
        List<WorkSchemaNodeAssignment> bundleAssignmentsBundleNotNull = workSeriesBundleAssignmentRepository.findByWorkSeriesSchemaBundleIsNotNull();
        Map<WorkSeriesSchemaBundle, List<WorkSchemaNodeAssignment>> collect = new HashMap<>(); bundleAssignmentsBundleNotNull.stream().collect(Collectors.groupingBy(
                WorkSchemaNodeAssignment::getWorkSchemaNode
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
}
