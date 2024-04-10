package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.ServiceLayers.Services.Utils.CollectionEntityHandler;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesBundleAssignmentRepository;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Dto.Generic.Primary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Secondary.WorkSeriesBundleAssignmentDto;
import com.futuredyme.Dto.Generic.Secondary.WorkSeriesSchemaBundleLeanDto;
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
public class WorkProjectSeriesSchemaServiceV1 {

    private static final Logger logger = LoggerFactory.getLogger(WorkProjectSeriesSchemaServiceV1.class);

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final WorkProjectSeriesDeliveryRepository workProjectSeriesDeliveryRepository;
    private final WorkSeriesBundleItemRepository workSeriesSchemaBundleItemRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private final DeliveryAllocationRepository deliveryAllocationRepository;

    private final WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository;
    private final OrganizationRepository organizationRepository;
    private final WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository;

    public WorkProjectSeriesSchemaServiceV1(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkProjectSeriesDeliveryRepository workProjectSeriesDeliveryRepository, WorkSeriesBundleItemRepository workSeriesSchemaBundleItemRepository, WorkTaskTypeRepository workTaskTypeRepository, DeliveryAllocationRepository deliveryAllocationRepository, PartyRepository partyRepository,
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

    @NotNull
    public static Map<Long, WorkTaskType> getLongWorkTaskTypeMap(WorkTaskTypeRepository workTaskTypeRepository, List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtoList) {
        return workProjectSeriesSchemaDtoList.stream()
                .map(WorkProjectSeriesSchemaDto::workTaskType)
                .map(WorkTaskTypeDto::getId)
                .distinct()
                .map(workTaskTypeRepository::getReferenceById)
                .collect(Collectors.toMap(
                        WorkTaskType::getId,
                        Function.identity()
                ));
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
        Map<Long, WorkTaskType> collect = getLongWorkTaskTypeMap(workTaskTypeRepository, seriesSchemaDtos);
        return WorkProjectSeriesSchemaDto.getHydrator(collect);
    }

    @Transactional
    public List<WorkSeriesBundleAssignmentDto> getByOrganizationId(List<Long> organizationIdList) {
        List<WorkSeriesBundleAssignment> byOrganizationIdIn = workProjectSeriesDeliveryRepository.findByOrganization_IdIn(organizationIdList);
        return byOrganizationIdIn.stream().map(WorkSeriesBundleAssignmentDto::extract).toList();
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
    public List<WorkSeriesBundleAssignmentDto> postAssignments(List<LongLongTuple> deliveryList) {
        Set<Long> partyIdSet = deliveryList.stream().map(LongLongTuple::longOne).collect(Collectors.toCollection(HashSet::new));
        List<Long> partyIdList = new ArrayList<>(partyIdSet);
        List<Long> list = deliveryList.stream().map(LongLongTuple::longTwo).toList();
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
        for (LongLongTuple longLongTuple : deliveryList) {
            WorkSeriesSchemaBundle workSeriesSchemaBundle = bundleIdToBundleMap.get(longLongTuple.longTwo());
            Optional.ofNullable(partyIdToDeliveryMap.get(longLongTuple.longOne()))
                    .ifPresent(delivery -> {
                        delivery.setSeriesSchemaBundle(workSeriesSchemaBundle);
                        partyIdSet.remove(longLongTuple.longOne());
                        postedDeliveries.add(delivery);
                    });
        }
        List<Organization> allById = organizationRepository.findAllById(partyIdList);
        Map<Long, Organization> partyMap = allById.stream().collect(Collectors.toMap(
                Organization::getId,
                Function.identity()
        ));
        for (LongLongTuple tuple : deliveryList) {
            Long l = tuple.longOne();
            if (!partyIdSet.contains(l)) continue;
            Organization organization = partyMap.get(l);
            WorkSeriesSchemaBundle schemaBundle = bundleIdToBundleMap.get(tuple.longTwo());
            WorkSeriesBundleAssignment workSeriesBundleAssignment = new WorkSeriesBundleAssignment(organization, schemaBundle);
            postedDeliveries.add(workSeriesBundleAssignment);
        }
        List<WorkSeriesBundleAssignment> bundleDeliveries = workProjectSeriesDeliveryRepository.saveAllAndFlush(postedDeliveries);
        return bundleDeliveries.stream().map(WorkSeriesBundleAssignmentDto::extract).toList();

    }

    @Transactional
    public List<WorkSeriesSchemaBundleLeanDto> putBundles(List<WorkSeriesSchemaBundleLeanDto> bundleList) {
        CollectionEntityHandler<
                        WorkSeriesSchemaBundle,
                        Long,
                        WorkSeriesBundleItem,
                        WorkProjectSeriesSchema,
                        UUID,
                        WorkSeriesSchemaBundleLeanDto
                        > bundleHandler = new CollectionEntityHandler<>(workSeriesSchemaBundleRepository, workSeriesSchemaBundleItemRepository, workProjectSeriesSchemaRepository, WorkSeriesBundleItem::new);
        return bundleHandler.putCollections(bundleList, (bundle, bundleDto) -> {
            bundle.setName(bundleDto.getName());
            return bundle;
        });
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
    public List<WorkSeriesBundleAssignmentDto> getAssignmentsByOrgTypeName(String typeName) {
        List<Organization> byOrganizationTypeName = organizationRepository.findByType_Name(typeName);
        List<Long> list = byOrganizationTypeName.stream().map(Organization::getId).toList();
        List<WorkSeriesBundleAssignment> bundleDeliveries = workSeriesBundleAssignmentRepository.findByOrganization_IdIn(list);
        return bundleDeliveries.stream().map(WorkSeriesBundleAssignmentDto::extract).toList();
    }

    @Transactional
    public List<String> deleteSchemas(List<String> schemaIdList) {
            workProjectSeriesSchemaRepository.deleteAllById(schemaIdList.stream().map(UUID::fromString).toList());
            return schemaIdList ;

    }
}
