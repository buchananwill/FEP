package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Controllers;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.*;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.WorkSeriesBundleDeliveryDto;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.WorkProjectSeriesSchemaDto;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.WorkSeriesSchemaBundleLeanDto;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkProjectSeriesDeliveryRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkSeriesBundleItemRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("api/workProjectSeriesSchemas")
@Profile("update-academic")
public class WorkProjectSeriesSchemaController {
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final WorkProjectSeriesDeliveryRepository workProjectSeriesDeliveryRepository;

    private final WorkSeriesBundleItemRepository workSeriesSchemaBundleItemRepository;

    public WorkProjectSeriesSchemaController(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkProjectSeriesDeliveryRepository workProjectSeriesDeliveryRepository, WorkSeriesBundleItemRepository workSeriesSchemaBundleItemRepository) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workProjectSeriesDeliveryRepository = workProjectSeriesDeliveryRepository;
        this.workSeriesSchemaBundleItemRepository = workSeriesSchemaBundleItemRepository;
    }

    @GetMapping
    @Transactional
    public ResponseEntity<Page<WorkProjectSeriesSchemaDto>> getAll(@PageableDefault(size = 10)Pageable pageable) {
        Page<WorkProjectSeriesSchema> entities = workProjectSeriesSchemaRepository.findAll(pageable);
        Page<WorkProjectSeriesSchemaDto> list = entities.map(WorkProjectSeriesSchemaDto::extract);
        return ResponseEntity.ok(list);
    }

    @GetMapping(value = "/knowledge-level-ordinal/{levelOrdinal}")
    @Transactional
    public ResponseEntity<Page<WorkProjectSeriesSchemaDto>> getByKnowledgeLevelOrdinal(@PathVariable Integer levelOrdinal, @PageableDefault(size = 10)Pageable pageable) {
        Page<WorkProjectSeriesSchema> entities = workProjectSeriesSchemaRepository.findByKnowledgeLevelOrdinal(levelOrdinal, pageable);
        Page<WorkProjectSeriesSchemaDto> list = entities.map(WorkProjectSeriesSchemaDto::extract);
        return ResponseEntity.ok(list);
    }

    @PostMapping(value = "/deliveries/by-party-id")
    @Transactional
    public ResponseEntity<List<WorkSeriesBundleDeliveryDto>> getByPartyId(@RequestBody List<Long> partyIdList) {
        List<WorkSeriesBundleDelivery> byPartyIdIn = workProjectSeriesDeliveryRepository.findByParty_IdIn(partyIdList);
        List<WorkSeriesBundleDeliveryDto> list = byPartyIdIn.stream().map(WorkSeriesBundleDeliveryDto::extract).toList();
        return ResponseEntity.ok(list);
    }

    @PostMapping(value ="/bundles/schema-id-list")
    @Transactional
    public ResponseEntity<List<WorkSeriesSchemaBundleLeanDto>> getByWorkProjectSeriesSchemaId(@RequestBody List<String> schemaIdList) {
        List<UUID> list = schemaIdList.stream().map(UUID::fromString).toList();
        List<WorkSeriesBundleItem> byWorkProjectSeriesSchemaIdIn = workSeriesSchemaBundleItemRepository.findByWorkProjectSeriesSchema_IdIn(list);
        List<WorkSeriesSchemaBundleLeanDto> schemaBundleLeanDtos = byWorkProjectSeriesSchemaIdIn.stream().collect(Collectors.groupingBy(
                WorkSeriesBundleItem::getWorkSeriesSchemaBundle
        )).entrySet().stream().map(WorkSeriesSchemaBundleLeanDto::extract).toList();
        return ResponseEntity.ok(schemaBundleLeanDtos);
    }


}
