package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import com.futuredyme.ServiceLayers.Repositories.StaticDeliveryAllocationItemRepository;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class StaticDeliveryAllocationItemService extends AbstractBaseService<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto, Long> {

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    private final CycleSubspanGroupService cycleSubspanGroupService;

    private final StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository;

    private final CycleSubspanService cycleSubspanService;

    public StaticDeliveryAllocationItemService(WorkProjectSeriesSchemaService workProjectSeriesSchemaService, CycleSubspanGroupService cycleSubspanGroupService, StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository, CycleSubspanService cycleSubspanService) {
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.cycleSubspanGroupService = cycleSubspanGroupService;
        this.staticDeliveryAllocationItemRepository = staticDeliveryAllocationItemRepository;
        this.cycleSubspanService = cycleSubspanService;
    }

    @Override
    protected Function<StaticDeliveryAllocationItemDto, StaticDeliveryAllocationItem> getEntityCreationFunction() {
        return staticDeliveryAllocationItemDto -> {
            CycleSubspanGroup cycleSubspanGroup = cycleSubspanGroupService.getEntityById(staticDeliveryAllocationItemDto.cycleSubspanGroupId());
            WorkProjectSeriesSchema workProjectSeriesSchema = workProjectSeriesSchemaService.getEntityById(staticDeliveryAllocationItemDto.getWorkProjectSeriesSchemaId());
            return workProjectSeriesSchema.addStaticDeliveryAllocationItem(cycleSubspanGroup);
        };
    }

    @Override
    protected PatchFromDto<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto> getPatchingFunction() {
        return (staticDeliveryAllocationItem, staticDeliveryAllocationItemDto) -> {
            CycleSubspanGroup cycleSubspanGroup = cycleSubspanGroupService.getEntityById(staticDeliveryAllocationItemDto.cycleSubspanGroupId());
            staticDeliveryAllocationItem.setCycleSubspanGroup(cycleSubspanGroup);
            return staticDeliveryAllocationItem;
        };
    }

    @Override
    protected JpaRepository<StaticDeliveryAllocationItem, Long> getRepository() {
        return staticDeliveryAllocationItemRepository;
    }

    @Override
    protected JpaSpecificationExecutor<StaticDeliveryAllocationItem> getSpecificationExecutor() {
        return staticDeliveryAllocationItemRepository;
    }

    public GenericTableRecord<WorkProjectSeriesSchemaDto, CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItemDto, UUID, Long, Long, Long> getTableDto(Long cycleId) {
        List<StaticDeliveryAllocationItem> staticDeliveryAllocationItems = staticDeliveryAllocationItemRepository.findByStaticDeliveryAllocation_Cycle_Id(cycleId);
        Map<Long, StaticDeliveryAllocationItem> longStaticDeliveryAllocationItemMap = MappingFunctions.mapIdsToEntities(staticDeliveryAllocationItems);
        Map<Long, StaticDeliveryAllocationItemDto> longStaticDeliveryAllocationItemDtoMap = MappingFunctions.replaceValuesKeepKeys(longStaticDeliveryAllocationItemMap, StaticDeliveryAllocationItem::convertToDto);
        Set<UUID> uuidSet = staticDeliveryAllocationItems.stream()
                .map(StaticDeliveryAllocationItem::getWorkProjectSeriesSchema)
                .map(WorkProjectSeriesSchema::getId)
                .collect(Collectors.toSet());
        List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = workProjectSeriesSchemaService.findAllWithGraph();
        List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtos = new ArrayList<>(MappingFunctions.listToOtherList(workProjectSeriesSchemaList, WorkProjectSeriesSchema::convertToDto));
        workProjectSeriesSchemaDtos.sort(Comparator.comparing(WorkProjectSeriesSchemaDto::name));
        List<CycleSubspanWithJoinsListDto> cycleSubspansWithJoinsListDtos = cycleSubspanService.getCycleSubspansWithJoinsListDtos(cycleId);
        Map<Long, CycleSubspanWithJoinsListDto> longCycleSubspanWithJoinsListDtoMap = MappingFunctions.mapIdsToEntities(cycleSubspansWithJoinsListDtos);
        Map<WorkProjectSeriesSchema, List<StaticDeliveryAllocationItem>> schemaToStaticItemsMap = staticDeliveryAllocationItems.stream().collect(Collectors.groupingBy(StaticDeliveryAllocationItem::getWorkProjectSeriesSchema));

        Map<WorkProjectSeriesSchema, Map<List<CycleSubspanWithJoinsListDto>, StaticDeliveryAllocationItem>> schemaStaticItemCycleSubspanMap = MappingFunctions.replaceValuesKeepKeys(schemaToStaticItemsMap,
                list -> csListToItemMap(list, longCycleSubspanWithJoinsListDtoMap));

        Map<WorkProjectSeriesSchema, Map<CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItem>> flattenedReversedMap = MappingFunctions.replaceValuesKeepKeys(
                schemaStaticItemCycleSubspanMap,
                StaticDeliveryAllocationItemService::reverseAndFlattenMap);
        Map<WorkProjectSeriesSchema, Map<Long, Long>> workProjectSeriesSchemaLongLongMap = MappingFunctions.replaceValuesKeepKeys(flattenedReversedMap, map -> map.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().getId(),
                        entry -> entry.getValue().getId()
                )));
        Map<UUID, Map<Long, Long>> uuidLongLongMap = MappingFunctions.replaceKeysKeepValues(workProjectSeriesSchemaLongLongMap, WorkProjectSeriesSchema::getId);

        return new GenericTableRecord<>(
                workProjectSeriesSchemaDtos, cycleSubspansWithJoinsListDtos,
                uuidLongLongMap,
                longStaticDeliveryAllocationItemDtoMap
        );

    }

    private static @NotNull Map<List<CycleSubspanWithJoinsListDto>, StaticDeliveryAllocationItem> csListToItemMap(List<StaticDeliveryAllocationItem> list, Map<Long, CycleSubspanWithJoinsListDto> longCycleSubspanWithJoinsListDtoMap) {
        return list.stream().collect(Collectors.toMap(
                staticDeliveryAllocationItem -> staticDeliveryAllocationItem.getCycleSubspans().stream().map(CycleSubspan::getId).map(longCycleSubspanWithJoinsListDtoMap::get).toList(),
                Function.identity()
        ));
    }

    private static @NotNull Map<CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItem> reverseAndFlattenMap(Map<List<CycleSubspanWithJoinsListDto>, StaticDeliveryAllocationItem> map) {
        Map<CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItem> result = new HashMap<>();
        for (Map.Entry<List<CycleSubspanWithJoinsListDto>, StaticDeliveryAllocationItem> innerEntry : map.entrySet()) {
            Set<Map.Entry<CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItem>> entrySet = getEntrySet(innerEntry);
            for (Map.Entry<CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItem> entry : entrySet) {
                if (result.put(entry.getKey(), entry.getValue()) != null) {
                    throw new IllegalStateException("Duplicate key");
                }
            }
        }
        return result;
    }

    private static @NotNull Set<Map.Entry<CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItem>> getEntrySet(Map.Entry<List<CycleSubspanWithJoinsListDto>, StaticDeliveryAllocationItem> innerEntry) {
        Map<CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItem> collect = new HashMap<>();
        List<CycleSubspanWithJoinsListDto> csList = innerEntry.getKey();
        for (CycleSubspanWithJoinsListDto item : csList) {
            if (collect.put(item, innerEntry.getValue()) != null) {
                throw new IllegalStateException("Duplicate key");
            }
        }
        return collect.entrySet();
    }
}
