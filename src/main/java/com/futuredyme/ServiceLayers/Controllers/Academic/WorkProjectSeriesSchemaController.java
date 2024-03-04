package com.futuredyme.ServiceLayers.Controllers.Academic;

import com.futuredyme.ServiceLayers.Dto.Academic.PartyIdBundleIdTuple;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkProjectSeriesSchemaDto;
import com.futuredyme.ServiceLayers.Dto.Academic.WorkSeriesBundleDeliveryDto;
import com.futuredyme.ServiceLayers.Dto.Academic.WorkSeriesSchemaBundleLeanDto;
import com.futuredyme.ServiceLayers.Services.Academic.WorkProjectSeriesSchemaService;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/workProjectSeriesSchemas")
@Profile("update-academic")
public class WorkProjectSeriesSchemaController {

    public final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    public WorkProjectSeriesSchemaController(WorkProjectSeriesSchemaService workProjectSeriesSchemaService) {

        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
    }


    @GetMapping
    public ResponseEntity<Page<WorkProjectSeriesSchemaDto>> getAll(@PageableDefault(size = 10)Pageable pageable) {
        Page<WorkProjectSeriesSchemaDto> all = workProjectSeriesSchemaService.getAll(pageable);
        return ResponseEntity.ok(all);
    }

    @GetMapping(value = "/knowledge-level-ordinal/{levelOrdinal}")
    public ResponseEntity<Page<WorkProjectSeriesSchemaDto>> getByKnowledgeLevelOrdinal(@PathVariable Integer levelOrdinal, @PageableDefault(size = 10)Pageable pageable) {
        return ResponseEntity.ok(workProjectSeriesSchemaService.getPageResponseEntity(levelOrdinal, pageable));
    }

    @PostMapping
    public ResponseEntity<List<WorkProjectSeriesSchemaDto>> createSchemas(@RequestBody List<WorkProjectSeriesSchemaDto> schemaDtos) {
        return ResponseEntity.ok(workProjectSeriesSchemaService.createEntities(schemaDtos));
    }

    @PutMapping
    public ResponseEntity<List<WorkProjectSeriesSchemaDto>> updateSchemas(@RequestBody List<WorkProjectSeriesSchemaDto> schemaDtos) {
        return ResponseEntity.ok(workProjectSeriesSchemaService.updateSchemasTransactionally(schemaDtos));
    }


    @PostMapping(value = "/deliveries/by-party-id")
    public ResponseEntity<List<WorkSeriesBundleDeliveryDto>> getByPartyId(@RequestBody List<Long> partyIdList) {
        List<WorkSeriesBundleDeliveryDto> list = workProjectSeriesSchemaService.getByPartyId(partyIdList);
        return ResponseEntity.ok(list);
    }
    @PostMapping(value = "/deliveries")
    public ResponseEntity<List<WorkSeriesBundleDeliveryDto>> postDeliveries(@RequestBody List<PartyIdBundleIdTuple> deliveryList) {
        List<WorkSeriesBundleDeliveryDto> list = workProjectSeriesSchemaService.postDeliveries(deliveryList);
        return ResponseEntity.ok(list);
    }

    @PostMapping(value ="/bundles/schema-id-list")
    public ResponseEntity<List<WorkSeriesSchemaBundleLeanDto>> getByWorkProjectSeriesSchemaId(@RequestBody List<String> schemaIdList) {
        List<WorkSeriesSchemaBundleLeanDto> schemaBundleLeanDtos = workProjectSeriesSchemaService.getByWorkProjectSeriesSchemaId(schemaIdList);
        return ResponseEntity.ok(schemaBundleLeanDtos);
    }

    @PutMapping(value = "/bundles")
    public ResponseEntity<List<WorkSeriesSchemaBundleLeanDto>> putWorkSeriesSchemaBundles(@RequestBody List<WorkSeriesSchemaBundleLeanDto> bundleList) {
        List<WorkSeriesSchemaBundleLeanDto> schemaBundleLeanDtos = workProjectSeriesSchemaService.putBundles(bundleList);
        return ResponseEntity.ok(schemaBundleLeanDtos);
    }
        @PostMapping(value = "/bundles")
    public ResponseEntity<List<WorkSeriesSchemaBundleLeanDto>> postWorkSeriesSchemaBundles(@RequestBody List<WorkSeriesSchemaBundleLeanDto> bundleList) {
        List<WorkSeriesSchemaBundleLeanDto> schemaBundleLeanDtos = workProjectSeriesSchemaService.postBundles(bundleList);
        return ResponseEntity.ok(schemaBundleLeanDtos);
    }
    @DeleteMapping(value = "/bundles")
    public ResponseEntity<List<Long>> deleteWorkSeriesSchemaBundles(@RequestBody List<Long> bundleIdList) {
        List<Long> schemaBundleLeanDtos = workProjectSeriesSchemaService.deleteBundles(bundleIdList);
        return ResponseEntity.ok(schemaBundleLeanDtos);
    }



}
