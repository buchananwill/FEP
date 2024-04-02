package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Data.Generic.MetaData.Intersections.IntersectionCollectionHandler;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesBundleAssignmentRepository;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Dto.Academic.PartyIdBundleIdTuple;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkProjectSeriesSchemaDto;
import com.futuredyme.ServiceLayers.Dto.Academic.WorkSeriesBundleDeliveryDto;
import com.futuredyme.ServiceLayers.Dto.Academic.WorkSeriesSchemaBundleLeanDto;
import com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions;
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

    private final WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository;
    private final OrganizationRepository organizationRepository;
    private final WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository;

    public WorkProjectSeriesSchemaService(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkProjectSeriesDeliveryRepository workProjectSeriesDeliveryRepository, WorkSeriesBundleItemRepository workSeriesSchemaBundleItemRepository, WorkTaskTypeRepository workTaskTypeRepository, DeliveryAllocationRepository deliveryAllocationRepository, PartyRepository partyRepository,
                                          WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository,
                                          OrganizationRepository organizationRepository,
                                          WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workProjectSeriesDeliveryRepository = workProjectSeriesDeliveryRepository;
        this.workSeriesSchemaBundleItemRepository = workSeriesSchemaBundleItemRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.deliveryAllocationRepository = deliveryAllocationRepository;
        this.workSeriesSchemaBundleRepository = workSeriesSchemaBundleRepository;
        this.organizationRepository = organizationRepository;
        this.workSeriesBundleAssignmentRepository = workSeriesBundleAssignmentRepository;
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
    public Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> getSchemaHydrator(List<WorkProjectSeriesSchemaDto> seriesSchemaDtos) {
        Map<Long, WorkTaskType> collect = workTaskTypeRepository.getLongWorkTaskTypeMap(seriesSchemaDtos);
        return WorkProjectSeriesSchemaDto.getHydrator(collect);
    }

    @Transactional
    public List<WorkSeriesBundleDeliveryDto> getByOrganizationId(List<Long> organizationIdList) {
        List<WorkSeriesBundleAssignment> byOrganizationIdIn = workProjectSeriesDeliveryRepository.findByOrganization_IdIn(organizationIdList);
        return byOrganizationIdIn.stream().map(WorkSeriesBundleDeliveryDto::extract).toList();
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
        Map<Long, WorkSeriesBundleAssignment> partyIdToDeliveryMap = workProjectSeriesDeliveryRepository.findByOrganization_IdIn(partyIdList).stream().collect(Collectors.toMap(
                delivery -> delivery.getOrganization().getId(),
                Function.identity()
        ));
        List<WorkSeriesBundleAssignment> postedDeliveries = new ArrayList<>();
        for (PartyIdBundleIdTuple partyIdBundleIdTuple : deliveryList) {
            WorkSeriesSchemaBundle workSeriesSchemaBundle = bundleIdToBundleMap.get(partyIdBundleIdTuple.bundleId());
            Optional.ofNullable(partyIdToDeliveryMap.get(partyIdBundleIdTuple.partyId()))
                    .ifPresent(delivery -> {
                        delivery.setSeriesSchemaBundle(workSeriesSchemaBundle);
                        partyIdSet.remove(partyIdBundleIdTuple.partyId());
                        postedDeliveries.add(delivery);
                    });
        }
        List<Organization> allById = organizationRepository.findAllById(partyIdList);
        Map<Long, Organization> partyMap = allById.stream().collect(Collectors.toMap(
                Organization::getId,
                Function.identity()
        ));
        for (PartyIdBundleIdTuple tuple : deliveryList) {
            Long l = tuple.partyId();
            if (!partyIdSet.contains(l)) continue;
            Organization organization = partyMap.get(l);
            WorkSeriesSchemaBundle schemaBundle = bundleIdToBundleMap.get(tuple.bundleId());
            WorkSeriesBundleAssignment workSeriesBundleAssignment = new WorkSeriesBundleAssignment(organization, schemaBundle);
            postedDeliveries.add(workSeriesBundleAssignment);
        }
        List<WorkSeriesBundleAssignment> bundleDeliveries = workProjectSeriesDeliveryRepository.saveAllAndFlush(postedDeliveries);
        return bundleDeliveries.stream().map(WorkSeriesBundleDeliveryDto::extract).toList();

    }

    @Transactional
    public List<WorkSeriesSchemaBundleLeanDto> putBundles(List<WorkSeriesSchemaBundleLeanDto> bundleList) {
        IntersectionCollectionHandler<
                WorkSeriesSchemaBundle,
                Long,
                WorkSeriesBundleItem,
                WorkProjectSeriesSchema,
                UUID,
                WorkSeriesSchemaBundleLeanDto
                > bundleHandler = new IntersectionCollectionHandler<>(workSeriesSchemaBundleRepository, workSeriesSchemaBundleItemRepository, workProjectSeriesSchemaRepository, WorkSeriesBundleItem::new);
        return bundleHandler.putCollections(bundleList, (bundle, bundleDto) -> bundle.setName(bundleDto.getName()));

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
        return MappingFunctions.mapIdsToEntities(workProjectSeriesSchemaRepository.findAllById(schemaIds));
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
        List<WorkSeriesBundleAssignment> bundleDeliveries = workSeriesBundleAssignmentRepository.findByOrganization_IdIn(list);
        return bundleDeliveries.stream().map(WorkSeriesBundleDeliveryDto::extract).toList();
    }

    @Transactional
    public List<String> deleteSchemas(List<String> schemaIdList) {
            workProjectSeriesSchemaRepository.deleteAllById(schemaIdList.stream().map(UUID::fromString).toList());
            return schemaIdList ;

    }
}
