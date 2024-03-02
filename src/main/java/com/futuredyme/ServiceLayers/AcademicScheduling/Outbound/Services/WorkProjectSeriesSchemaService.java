package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Services;

import com.futuredyme.Data.Domain.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkTaskTypeRepository;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.WorkProjectSeriesSchemaDto;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.WorkSeriesBundleDeliveryDto;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.WorkSeriesSchemaBundleLeanDto;
import com.futuredyme.ServiceLayers.Database.Repositories.DeliveryAllocationRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkProjectSeriesDeliveryRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkSeriesBundleItemRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkProjectSeriesSchemaService {

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final WorkProjectSeriesDeliveryRepository workProjectSeriesDeliveryRepository;
    private final WorkSeriesBundleItemRepository workSeriesSchemaBundleItemRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private final DeliveryAllocationRepository deliveryAllocationRepository;

    public WorkProjectSeriesSchemaService(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkProjectSeriesDeliveryRepository workProjectSeriesDeliveryRepository, WorkSeriesBundleItemRepository workSeriesSchemaBundleItemRepository, WorkTaskTypeRepository workTaskTypeRepository, DeliveryAllocationRepository deliveryAllocationRepository) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workProjectSeriesDeliveryRepository = workProjectSeriesDeliveryRepository;
        this.workSeriesSchemaBundleItemRepository = workSeriesSchemaBundleItemRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.deliveryAllocationRepository = deliveryAllocationRepository;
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
    public List<WorkSeriesSchemaBundleLeanDto> getByWorkProjectSeriesSchemaId(List<String> schemaIdList) {
        List<UUID> list = schemaIdList.stream().map(UUID::fromString).toList();
        List<WorkSeriesBundleItem> byWorkProjectSeriesSchemaIdIn = workSeriesSchemaBundleItemRepository.findByWorkProjectSeriesSchema_IdIn(list);
        return byWorkProjectSeriesSchemaIdIn.stream().collect(Collectors.groupingBy(
                WorkSeriesBundleItem::getWorkSeriesSchemaBundle
        )).entrySet().stream().map(WorkSeriesSchemaBundleLeanDto::extract).toList();
    }
}
