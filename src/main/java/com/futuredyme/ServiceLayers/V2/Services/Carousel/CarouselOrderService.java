package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.Dto.CarouselOrderSummaryDto;
import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Dto.Generic.Secondary.CarouselOrderDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Dto.Generic.Utility.ChordMapWithMetaData;
import com.futuredyme.Dto.Generic.Utility.HeatMapDatumWithLabel;
import com.futuredyme.Dto.Generic.Utility.HeatMapSeries;
import com.futuredyme.Dto.mapping.WorkProjectSeriesSchemaMapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Scheduling.Carousel.Matrix.CarouselMatrix;
import com.futuredyme.Scheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.Utils.DataViz.CoAppearanceTupleMapper;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CarouselOrderService extends AbstractCollectionBatchService<CarouselOrder, CarouselOrderDto, CarouselOrderItem, WorkProjectSeriesSchema, Long, CarouselOrderItemDto> {

    public static final String KEYS = "keys";
    public static final String ENTITY_IDS = "entityIds";
    private static final Logger log = LoggerFactory.getLogger(CarouselOrderService.class);
    private final CarouselOrderRepository carouselOrderRepository;
    private final CarouselOrderItemRepository carouselOrderItemRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final UserRoleRepository userRoleRepository;

    private final CarouselOptionService carouselOptionService;
    private final CarouselGroupRepository carouselGroupRepository;
    private final ElectiveCarouselOptimisation electiveCarouselOptimisation;
    private final PersonRepository personRepository;
    private final WorkProjectSeriesSchemaMapper workProjectSeriesSchemaMapper;
    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;
    private final CarouselOrderSummaryService carouselOrderSummaryService;

    public CarouselOrderService(CarouselOrderRepository carouselOrderRepository, CarouselOrderItemRepository carouselOrderItemRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, UserRoleRepository userRoleRepository, CarouselOptionService carouselOptionService, WorkSchemaNodeRepository workSchemaNodeRepository, CarouselGroupRepository carouselGroupRepository, ElectiveCarouselOptimisation electiveCarouselOptimisation,
                                PersonRepository personRepository, WorkProjectSeriesSchemaMapper workProjectSeriesSchemaMapper, WorkProjectSeriesSchemaService workProjectSeriesSchemaService, CarouselOrderSummaryService carouselOrderSummaryService) {
        this.carouselOrderRepository = carouselOrderRepository;
        this.carouselOrderItemRepository = carouselOrderItemRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.userRoleRepository = userRoleRepository;
        this.carouselOptionService = carouselOptionService;
        this.carouselGroupRepository = carouselGroupRepository;
        this.electiveCarouselOptimisation = electiveCarouselOptimisation;
        this.personRepository = personRepository;
        this.workProjectSeriesSchemaMapper = workProjectSeriesSchemaMapper;
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.carouselOrderSummaryService = carouselOrderSummaryService;
    }

    @Transactional(readOnly = true)
    public List<HeatMapSeries<String>> getCoAppearanceHeatMap(CarouselGroupDto carouselGroupDto) {
        List<CarouselOrder> entitiesFromDtoExampleList = getEntitiesFromDtoExampleList(List.of(CarouselOrderDto.exampleWithCarouselGroupDto(carouselGroupDto)));
        Set<Set<WorkProjectSeriesSchema>> schemaSetSet = entitiesFromDtoExampleList.stream()
                .map(CarouselOrder::getOrderItems)
                .map(list -> list.stream().filter(CarouselOrderItem::isActive).map(CarouselOrderItem::getWorkProjectSeriesSchema).toList())
                .map(HashSet::new)
                .collect(Collectors.toSet());
        CoAppearanceTupleMapper<WorkProjectSeriesSchema> schemaCoAppearanceTupleMapper = new CoAppearanceTupleMapper<>(schemaSetSet);
        BiMap<WorkProjectSeriesSchema, WorkProjectSeriesSchema, AtomicInteger> coAppearanceCountMap = schemaCoAppearanceTupleMapper.getCoAppearanceCountMap();

        List<HeatMapSeries<String>> heatMapSeriesList = coAppearanceCountMap.entrySet().stream()
                .map(CarouselOrderService::convertToHeatMapSeries)
                .sorted((dataSeries1, dataSeries2) -> {
                    Float series1Sum = dataSeries1.data().stream().map(HeatMapDatumWithLabel::y).reduce(Float::sum).orElse(0F);
                    Float series2Sum = dataSeries2.data().stream().map(HeatMapDatumWithLabel::y).reduce(Float::sum).orElse(0F);
                    return series2Sum.compareTo(series1Sum);
                })
                .toList();
        Map<String, HeatMapSeries<String>> entityIdToSeriesMap = heatMapSeriesList.stream().collect(Collectors.toMap(
                HeatMapSeries::entityId,
                series -> series
        ));
        return heatMapSeriesList.stream()
                .map(series -> {
                    Map<String, HeatMapDatumWithLabel<String>> datumMap = series.data().stream().collect(Collectors.toMap(
                            HeatMapDatumWithLabel::entityId,
                            datum -> datum
                    ));
                    List<HeatMapDatumWithLabel<String>> sortedInnerList = heatMapSeriesList.stream()
                            .map(HeatMapSeries::entityId)
                            .map(entityId -> Optional.ofNullable(datumMap.get(entityId)).orElse(new HeatMapDatumWithLabel<String>(entityId, entityIdToSeriesMap.get(entityId).id(), 0F)))
                            .toList();
                    return new HeatMapSeries<>(series.entityId(), series.id(), sortedInnerList);
                }).toList();
    }

    @Transactional(readOnly = true)
    public ChordMapWithMetaData<Map<String, List<String>>> getChordMap(CarouselGroupDto carouselGroupDto) {
        List<HeatMapSeries<String>> coAppearanceHeatMap = getCoAppearanceHeatMap(carouselGroupDto);
        List<List<Integer>> simplifiedListList = coAppearanceHeatMap.stream().map(series -> series.data().stream().map(HeatMapDatumWithLabel::y).map(Math::round).toList()).toList();
        Map<String, List<String>> metaDataList = new HashMap<>();
        coAppearanceHeatMap.forEach(series -> {
            metaDataList.computeIfAbsent(KEYS, k -> new ArrayList<>()).add(series.id());
            metaDataList.computeIfAbsent(ENTITY_IDS, k -> new ArrayList<>()).add(series.entityId());
        });
        return new ChordMapWithMetaData<>(metaDataList, simplifiedListList);
    }

    @Transactional
    public List<CarouselOrderDto> resetCarouselGroupAssignments(CarouselGroupDto carouselGroupDto) {
        CarouselOrderDto carouselOrderDto = CarouselOrderDto.exampleWithCarouselGroupDto(carouselGroupDto);
        List<CarouselOrder> carouselOrderList = super.getEntitiesFromDtoExampleList(List.of(carouselOrderDto));
        if (carouselOrderList.isEmpty()) return new ArrayList<>();
        CarouselGroup carouselGroup = carouselOrderList.get(0).getCarouselGroup();
        List<CarouselOrder> carouselOrders = this.resetCarouselAssignments(carouselGroup, carouselOrderList);
        carouselOrderRepository.flush();
        return carouselOrders.stream()
                .map(CarouselOrder::convertToDto)
                .toList();
    }

    @Override
    protected JpaRepository<CarouselOrder, UUID> getRepository() {
        return carouselOrderRepository;
    }

    @Override
    protected Specification<CarouselOrder> createSpecFromDto(CarouselOrderDto carouselOrderDto) {
        @Nullable Long carouselGroupId = carouselOrderDto.getCarouselGroupId();
        Long userRoleId = carouselOrderDto.getUserRoleId();
        Specification<CarouselOrder> carouselGroupSpec = SpecificationUtils.createSpecification(root -> root.get("carouselGroup").get("id"), carouselGroupId);
        Specification<CarouselOrder> userRoleSpec = SpecificationUtils.createSpecification(root -> root.get("userRole").get("id"), userRoleId);
        return carouselGroupSpec.and(userRoleSpec);
    }

    @Override
    protected JpaSpecificationExecutor<CarouselOrder> getSpecificationExecutor() {
        return carouselOrderRepository;
    }

    @Override
    protected Function<CarouselOrderDto, CarouselOrder> getEntityCreationWithoutItemsFunction() {
        return carouselOrderDto -> {
            Long userRoleId = carouselOrderDto.getUserRoleId();
            if (userRoleId == null) throw new IllegalArgumentException("Must supply userRoleId for Carousel Order");

            CarouselGroup carouselGroup = carouselGroupRepository.findById(carouselOrderDto.getCarouselGroupId()).orElseThrow();
            UserRole userRole = userRoleRepository.findById(userRoleId).orElseThrow();
            return carouselGroup.addOrder(userRole);
        };
    }

    @Override
    protected BiConsumer<CarouselOrderItem, CarouselOrderItemDto> getMetaDataPatcher() {
        return ((carouselOrderItem, carouselOrderItemDto) -> {
            Long assignedOptionIdFromDto = carouselOrderItemDto.getCarouselOptionId();
            if (assignedOptionIdFromDto == null) {
                carouselOrderItem.setCarouselOption(null);
            } else {
                CarouselOption entityById = carouselOptionService.getEntityById(assignedOptionIdFromDto);
                carouselOrderItem.setCarouselOption(entityById);
            }
            carouselOrderItem.setActive(carouselOrderItemDto.getActive());
            carouselOrderItem.setPreferencePosition(carouselOrderItemDto.getPreferencePosition());
        });
    }

    @Override
    protected JpaRepository<CarouselOrderItem, Long> getItemRepository() {
        return carouselOrderItemRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, Long> getEntityReferencedRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaSpecificationExecutor<CarouselOrderItem> getItemExecutor() {
        return carouselOrderItemRepository;
    }

    @Override
    protected Specification<CarouselOrderItem> getCollectionIdItemSpecification(List<UUID> idList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get("carouselOrder").get("id"), idList);
    }

    @Override
    protected BiFunction<CarouselOrder, WorkProjectSeriesSchema, CarouselOrderItem> getCollectionElementItemMapper() {
        return CarouselOrder::addItem;
    }

    @Override
    protected PatchFromDto<CarouselOrder, CarouselOrderDto> getPutEntityItselfFunction() {
        return (carouselOrder, carouselOrderDto) -> carouselOrder;
    }



    @Override

    protected Function<Map<CarouselOrder, List<CarouselOrderItem>>, List<CarouselOrderDto>> getMapToDtoListFunction() {
        return carouselOrderListMap -> carouselOrderListMap.keySet().stream()
                .map(order -> new CarouselOrderDto(
                        order.getId(),
                        carouselOrderListMap.get(order).stream().map(CarouselOrderItem::convertToDto).toList().stream().collect(Collectors.toMap(
                                        CarouselOrderItemDto::getWorkProjectSeriesSchemaId,
                                        Function.identity()
                                )),
                        order.getUserRole().getId(),
                        order.getCarouselGroup().getId()
                )).toList();
    }

    private static HeatMapSeries<String> convertToHeatMapSeries(Map.Entry<WorkProjectSeriesSchema, Map<WorkProjectSeriesSchema, AtomicInteger>> outerEntry) {
        WorkProjectSeriesSchema row = outerEntry.getKey();
        Map<WorkProjectSeriesSchema, AtomicInteger> dataSeries = outerEntry.getValue();
        List<HeatMapDatumWithLabel<String>> heatMapDatumList = dataSeries.entrySet().stream()
                .map(innerEntry -> {
                            WorkProjectSeriesSchema column = innerEntry.getKey();
                            int count = innerEntry.getValue().get();
                            return new HeatMapDatumWithLabel<>(
                                    column.getId().toString(),
                                    column.getSubjectNamePrefix(),
                                    (float) count
                            );
                        }

                ).toList();

        return new HeatMapSeries<>(
                row.getId().toString(),
                row.getSubjectNamePrefix(),
                heatMapDatumList
        );
    }

    public List<CarouselOrder> resetCarouselAssignments(CarouselGroup carouselGroup, List<CarouselOrder> carouselOrderList) {
        // Remove old options.
        CarouselMatrix<WorkProjectSeriesSchema> workProjectSeriesSchemaCarouselMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(carouselOrderList, carouselGroup);
        List<CarouselOption> carouselOptions = carouselGroup.getCarouselOptions();
        carouselOptionService.deleteEntitiesInList(carouselOptions);

        // Set up new ones.
        electiveCarouselOptimisation.assignOrderItemsToCarousels(workProjectSeriesSchemaCarouselMatrix, carouselOrderList, carouselGroup.getCarousels());
        List<CarouselOrderItem> orderItemList = carouselOrderList.stream()
                .map(CarouselOrder::getOrderItems)
                .flatMap(List::stream)
                .filter(CarouselOrderItem::isActive)
                .toList();
        List<CarouselOption> carouselOptionList = carouselGroup.getCarouselOptions();
        carouselOptionService.saveAll(carouselOptionList);

        // Optimise.
        electiveCarouselOptimisation.balanceCarouselOptions(orderItemList);
        return carouselOrderList;
    }


    public List<CarouselOrderDto> postCarouselOrdersForNewUsers(List<CarouselOrderSummaryDto> carouselOrderSummaryDtoList) {
        Map<String, List<CarouselOrderSummaryDto>> carouselGroupToOrderMap = carouselOrderSummaryDtoList.stream().collect(Collectors.groupingBy(CarouselOrderSummaryDto::getCarouselGroupName));
        List<CarouselOrderDto> responseList = new ArrayList<>();
        for (Map.Entry<String, List<CarouselOrderSummaryDto>> stringListEntry : carouselGroupToOrderMap.entrySet()) {
            List<CarouselOrderDto> carouselOrderDtos = carouselOrderSummaryService.postCarouselOrdersForNewUsers(stringListEntry.getKey(), stringListEntry.getValue());
            responseList.addAll(carouselOrderDtos);
        }

        return responseList;

    }


}
