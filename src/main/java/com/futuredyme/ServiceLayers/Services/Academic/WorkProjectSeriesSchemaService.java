package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Data.Domain.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.Generic.MetaData.Intersections.IntersectionHandler;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDeliveryRepository;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Dto.Academic.PartyIdBundleIdTuple;
import com.futuredyme.ServiceLayers.Database.Repositories.*;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkProjectSeriesSchemaDto;
import com.futuredyme.ServiceLayers.Dto.Academic.WorkSeriesBundleDeliveryDto;
import com.futuredyme.ServiceLayers.Dto.Academic.WorkSeriesSchemaBundleLeanDto;
import com.futuredyme.ServiceLayers.Services.Generic.GraphFunctions;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkProjectSeriesSchemaService {

    private static final Logger logger = LoggerFactory.getLogger(WorkProjectSeriesSchemaService.class);

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final WorkProjectSeriesDeliveryRepository workProjectSeriesDeliveryRepository;
    private final WorkSeriesBundleItemRepository workSeriesSchemaBundleItemRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private final DeliveryAllocationRepository deliveryAllocationRepository;

    private final PartyRepository partyRepository;
    private final WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository;
    private final OrganizationRepository organizationRepository;
    private final WorkSeriesBundleDeliveryRepository workSeriesBundleDeliveryRepository;

    public WorkProjectSeriesSchemaService(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkProjectSeriesDeliveryRepository workProjectSeriesDeliveryRepository, WorkSeriesBundleItemRepository workSeriesSchemaBundleItemRepository, WorkTaskTypeRepository workTaskTypeRepository, DeliveryAllocationRepository deliveryAllocationRepository, PartyRepository partyRepository,
                                          WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository,
                                          OrganizationRepository organizationRepository,
                                          WorkSeriesBundleDeliveryRepository workSeriesBundleDeliveryRepository) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workProjectSeriesDeliveryRepository = workProjectSeriesDeliveryRepository;
        this.workSeriesSchemaBundleItemRepository = workSeriesSchemaBundleItemRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.deliveryAllocationRepository = deliveryAllocationRepository;
        this.partyRepository = partyRepository;
        this.workSeriesSchemaBundleRepository = workSeriesSchemaBundleRepository;
        this.organizationRepository = organizationRepository;
        this.workSeriesBundleDeliveryRepository = workSeriesBundleDeliveryRepository;
    }

    @Transactional
    public List<WorkProjectSeriesSchemaDto> updateSchemasTransactionally(List<WorkProjectSeriesSchemaDto> schemaDtos) {
        Map<UUID, WorkProjectSeriesSchemaDto> dtoToIdMap = new HashMap<>();
        schemaDtos.forEach(schema -> {
            dtoToIdMap.put(schema.id(), schema);
        });
        List<WorkProjectSeriesSchema> allById = workProjectSeriesSchemaRepository.findAllById(dtoToIdMap.keySet());
        List<DeliveryAllocation> allocationsToDelete = new ArrayList<>();
        allById.forEach(schema -> {
            WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto = dtoToIdMap.get(schema.getId());
            schema.setWorkProjectBandwidth(workProjectSeriesSchemaDto.workProjectBandwidth());
            schema.setName(workProjectSeriesSchemaDto.name());
            schema.setAllocationType(AllocationType.valueOf(workProjectSeriesSchemaDto.allocationType()));
            allocationsToDelete.addAll(schema.getDeliveryAllocations());
            schema.addDeliveryAllocations(workProjectSeriesSchemaDto.convertAllocationToIntegerList());

        });
        List<WorkProjectSeriesSchema> mutable = new ArrayList<>(allById);

        deliveryAllocationRepository.deleteAll(allocationsToDelete);
        List<WorkProjectSeriesSchema> workProjectSeriesSchemas = workProjectSeriesSchemaRepository.saveAllAndFlush(mutable);


        return workProjectSeriesSchemas.stream().map(WorkProjectSeriesSchemaDto::extract).toList();
    }

    @Transactional
    public List<WorkProjectSeriesSchemaDto> createEntities(List<WorkProjectSeriesSchemaDto> schemaDtos) {
        Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> hydrator = getSchemaHydrator(schemaDtos);
        List<WorkProjectSeriesSchema> schemaList = schemaDtos.stream().map(hydrator).toList();
        workProjectSeriesSchemaRepository.saveAllAndFlush(schemaList);
        return schemaList.stream().map(WorkProjectSeriesSchemaDto::extract).toList();
    }

    @Transactional
    public Page<WorkProjectSeriesSchemaDto> getPageResponseEntity(Integer levelOrdinal, Pageable pageable) {
        Page<WorkProjectSeriesSchema> entities = workProjectSeriesSchemaRepository.findByKnowledgeLevelOrdinal(levelOrdinal, pageable);
        return entities.map(WorkProjectSeriesSchemaDto::extract);
    }

    @Transactional
    public Page<WorkProjectSeriesSchemaDto> getAll(Pageable pageable) {
        Page<WorkProjectSeriesSchema> entities = workProjectSeriesSchemaRepository.findAll(pageable);
        return entities.map(WorkProjectSeriesSchemaDto::extract);
    }

    @NotNull
    public Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> getSchemaHydrator(List<WorkProjectSeriesSchemaDto> schemaDtos) {
        Map<Long, WorkTaskType> collect = workTaskTypeRepository.getLongWorkTaskTypeMap(schemaDtos);
        return WorkProjectSeriesSchemaDto.getHydrator(collect);
    }

    @Transactional
    public List<WorkSeriesBundleDeliveryDto> getByPartyId(List<Long> partyIdList) {
        List<WorkSeriesBundleDelivery> byPartyIdIn = workProjectSeriesDeliveryRepository.findByParty_IdIn(partyIdList);
        return byPartyIdIn.stream().map(WorkSeriesBundleDeliveryDto::extract).toList();
    }

    @Transactional
    public List<WorkSeriesSchemaBundleLeanDto> getBundlesByWorkProjectSeriesSchemaId(List<String> schemaIdList) {
        List<UUID> list = schemaIdList.stream().map(UUID::fromString).toList();
        List<WorkSeriesBundleItem> byWorkProjectSeriesSchemaIdIn = workSeriesSchemaBundleItemRepository.findByWorkProjectSeriesSchema_IdIn(list);
        return byWorkProjectSeriesSchemaIdIn.stream().collect(Collectors.groupingBy(
                WorkSeriesBundleItem::getWorkSeriesSchemaBundle
        )).entrySet().stream().map(WorkSeriesSchemaBundleLeanDto::extract).toList();
    }

    /**
     * This is a generalizable logic pattern. Write a type-generic method taking functional parameters if necessary.
     * */
    @Transactional
    public List<WorkSeriesBundleDeliveryDto> postDeliveries(List<PartyIdBundleIdTuple> deliveryList) {
        Set<Long> partyIdSet = deliveryList.stream().map(PartyIdBundleIdTuple::partyId).collect(Collectors.toCollection(HashSet::new));
        List<Long> partyIdList = new ArrayList<>(partyIdSet);
        List<Long> list = deliveryList.stream().map(PartyIdBundleIdTuple::bundleId).toList();
        Map<WorkSeriesSchemaBundle, List<WorkSeriesBundleItem>> schemaBundleListMap = workSeriesSchemaBundleItemRepository.findByWorkSeriesSchemaBundle_IdIn(list).stream().collect(Collectors.groupingBy(WorkSeriesBundleItem::getWorkSeriesSchemaBundle));
        Map<Long, WorkSeriesSchemaBundle> bundleIdToBundleMap = schemaBundleListMap.keySet().stream().collect(Collectors.toMap(
                WorkSeriesSchemaBundle::getId,
                Function.identity()
        ));
        Map<Long, WorkSeriesBundleDelivery> partyIdToDeliveryMap = workProjectSeriesDeliveryRepository.findByParty_IdIn(partyIdList).stream().collect(Collectors.toMap(
                delivery -> delivery.getParty().getId(),
                Function.identity()
        ));
        List<WorkSeriesBundleDelivery> postedDeliveries = new ArrayList<>();
        for (PartyIdBundleIdTuple partyIdBundleIdTuple : deliveryList) {
            WorkSeriesSchemaBundle workSeriesSchemaBundle = bundleIdToBundleMap.get(partyIdBundleIdTuple.bundleId());
            Optional.ofNullable(partyIdToDeliveryMap.get(partyIdBundleIdTuple.partyId()))
                    .ifPresent(delivery -> {
                        delivery.setSeriesSchemaBundle(workSeriesSchemaBundle);
                        partyIdSet.remove(partyIdBundleIdTuple.partyId());
                        postedDeliveries.add(delivery);
                    });
        }
        List<Party> allById = partyRepository.findAllById(partyIdList);
        Map<Long, Party> partyMap = allById.stream().collect(Collectors.toMap(
                Party::getId,
                Function.identity()
        ));
        for (PartyIdBundleIdTuple tuple : deliveryList) {
            Long l = tuple.partyId();
            if (!partyIdSet.contains(l)) continue;
            Party party = partyMap.get(l);
            WorkSeriesSchemaBundle schemaBundle = bundleIdToBundleMap.get(tuple.bundleId());
            WorkSeriesBundleDelivery workSeriesBundleDelivery = new WorkSeriesBundleDelivery(party, schemaBundle);
            postedDeliveries.add(workSeriesBundleDelivery);
        }
        List<WorkSeriesBundleDelivery> bundleDeliveries = workProjectSeriesDeliveryRepository.saveAllAndFlush(postedDeliveries);
        return bundleDeliveries.stream().map(WorkSeriesBundleDeliveryDto::extract).toList();

    }

    @Transactional
    public List<WorkSeriesSchemaBundleLeanDto> putBundles(List<WorkSeriesSchemaBundleLeanDto> bundleList) {
        IntersectionHandler<WorkSeriesSchemaBundle, WorkSeriesBundleItem, WorkProjectSeriesSchema, UUID, WorkSeriesSchemaBundleLeanDto> bundleHandler = new IntersectionHandler<>(workSeriesSchemaBundleRepository, workSeriesSchemaBundleItemRepository, workProjectSeriesSchemaRepository, WorkSeriesBundleItem::new);
        return bundleHandler.putCollections(bundleList);

//        List<Long> ids = GraphFunctions.getIds(bundleList);
//        List<WorkSeriesSchemaBundle> allById = workSeriesSchemaBundleRepository.findAllById(ids);
//        Map<UUID, WorkProjectSeriesSchema> idToSchemaMap = getUuidWorkProjectSeriesSchemaMap(bundleList);
//        Map<Long, WorkSeriesSchemaBundle> idToBundleMap = GraphFunctions.mapIdsToEntities(allById);
//        Set<WorkSeriesBundleItem> deletionSet = new HashSet<>();
//
//        for (WorkSeriesSchemaBundleLeanDto bundleLeanDto : bundleList) {
//            WorkSeriesSchemaBundle workSeriesSchemaBundle = idToBundleMap.get(bundleLeanDto.getId());
//            Set<UUID> workProjectSeriesSchemaIds = bundleLeanDto.getWorkProjectSeriesSchemaIds().stream().map(UUID::fromString).collect(Collectors.toSet());
//            List<WorkSeriesBundleItem> workSeriesBundleItems = workSeriesSchemaBundle.getWorkSeriesBundleItems();
//            Map<UUID, WorkSeriesBundleItem> schemaIdToItemMap = workSeriesBundleItems.stream().collect(Collectors.toMap(
//                            item -> item.getWorkProjectSeriesSchema().getId(),
//                            Function.identity()
//                    )
//            );
//            Map<Boolean, List<WorkSeriesBundleItem>> deleteIfTrue = workSeriesBundleItems.stream().collect(Collectors.partitioningBy(item -> !workProjectSeriesSchemaIds.contains(item.getWorkProjectSeriesSchema().getId())));
//            List<WorkSeriesBundleItem> notDeleting = new ArrayList<>(deleteIfTrue.get(false));
//            workSeriesBundleItems.clear();
//            workSeriesBundleItems.addAll(notDeleting);
//            deletionSet.addAll(deleteIfTrue.get(true));
//
//            for (UUID workProjectSeriesSchemaId : workProjectSeriesSchemaIds) {
//                if (!schemaIdToItemMap.containsKey(workProjectSeriesSchemaId)) {
//                    workSeriesBundleItems.add(new WorkSeriesBundleItem(workSeriesSchemaBundle, idToSchemaMap.get(workProjectSeriesSchemaId)));
//                }
//            }
//
//            workSeriesSchemaBundle.setName(bundleLeanDto.getName());
//
//        }
//        workSeriesSchemaBundleItemRepository.deleteAll(deletionSet);
//        workSeriesSchemaBundleRepository.saveAllAndFlush(allById);
//
//        return allById.stream().map(WorkSeriesSchemaBundleLeanDto::extract).toList();
    }

    @Transactional
    public List<WorkSeriesSchemaBundleLeanDto> postBundles(List<WorkSeriesSchemaBundleLeanDto> bundleList) {
        Map<UUID, WorkProjectSeriesSchema> uuidWorkProjectSeriesSchemaMap = getUuidWorkProjectSeriesSchemaMap(bundleList);
        List<WorkSeriesSchemaBundle> bundles = new ArrayList<>();
        for (WorkSeriesSchemaBundleLeanDto workSeriesSchemaBundleLeanDto : bundleList) {
            WorkSeriesSchemaBundle workSeriesSchemaBundle = new WorkSeriesSchemaBundle(workSeriesSchemaBundleLeanDto.getName());
            List<WorkSeriesBundleItem> workSeriesBundleItems = workSeriesSchemaBundle.getWorkSeriesBundleItems();
            for (String workProjectSeriesSchemaId : workSeriesSchemaBundleLeanDto.getWorkProjectSeriesSchemaIds()) {
                workSeriesBundleItems.add(new WorkSeriesBundleItem(workSeriesSchemaBundle, uuidWorkProjectSeriesSchemaMap.get(UUID.fromString(workProjectSeriesSchemaId))));
            }
            bundles.add(workSeriesSchemaBundle);
        }
        workSeriesSchemaBundleRepository.saveAllAndFlush(bundles);
        return bundles.stream().map(WorkSeriesSchemaBundleLeanDto::extract).toList();
    }
    @NotNull
    private Map<UUID, WorkProjectSeriesSchema> getUuidWorkProjectSeriesSchemaMap(List<WorkSeriesSchemaBundleLeanDto> bundleList) {
        Set<UUID> schemaIds = bundleList.stream().map(WorkSeriesSchemaBundleLeanDto::getWorkProjectSeriesSchemaIds).flatMap(List::stream).map(UUID::fromString).collect(Collectors.toSet());
        return GraphFunctions.mapIdsToEntities(workProjectSeriesSchemaRepository.findAllById(schemaIds));
    }


    @Transactional
    public List<Long> deleteBundles(List<Long> bundleIdList) {
        try {
        workSeriesSchemaBundleRepository.deleteAllById(bundleIdList);
        return bundleIdList ;

        } catch (RuntimeException e) {
            logger.error(e.getMessage());
            return new ArrayList<>();
        }
    }

    @Transactional
    public List<WorkProjectSeriesSchemaDto> getSchemasByIdList(List<String> uuidStringList) {
        return workProjectSeriesSchemaRepository.findAllById(uuidStringList.stream().map(UUID::fromString).toList())
                .stream().map(WorkProjectSeriesSchemaDto::extract).toList();
    }

    @Transactional
    public List<WorkSeriesBundleDeliveryDto> getDeliveriesByOrgTypeName(String typeName) {
        List<Organization> byOrganizationTypeName = organizationRepository.findByOrganizationType_Name(typeName);
        List<Long> list = byOrganizationTypeName.stream().map(Organization::getId).toList();
        List<WorkSeriesBundleDelivery> bundleDeliveries = workSeriesBundleDeliveryRepository.findByParty_IdIn(list);
        return bundleDeliveries.stream().map(WorkSeriesBundleDeliveryDto::extract).toList();
    }
}
