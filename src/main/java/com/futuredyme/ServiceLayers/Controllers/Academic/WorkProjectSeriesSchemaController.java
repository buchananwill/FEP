package com.futuredyme.ServiceLayers.Controllers.Academic;

import com.futuredyme.ServiceLayers.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.ServiceLayers.Dto.Generic.Primary.WorkProjectSeriesSchemaDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.WorkSeriesBundleAssignmentDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.WorkSeriesSchemaBundleLeanDto;
import com.futuredyme.ServiceLayers.Services.Academic.WorkProjectSeriesSchemaService;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.futuredyme.ServiceLayers.Controllers.Generic.PartyController.UPDATE_ACADEMIC;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/workProjectSeriesSchemas")
@Profile(UPDATE_ACADEMIC)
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

    @PostMapping("/byIdList")
    public ResponseEntity<List<WorkProjectSeriesSchemaDto>> getSchemas(@RequestBody List<String> uuidStringList) {
        return ResponseEntity.ok(workProjectSeriesSchemaService.getSchemasByIdList(uuidStringList));
    }

    @PutMapping
    public ResponseEntity<List<WorkProjectSeriesSchemaDto>> updateSchemas(@RequestBody List<WorkProjectSeriesSchemaDto> schemaDtos) {
        return ResponseEntity.ok(workProjectSeriesSchemaService.updateSchemasTransactionally(schemaDtos));
    }
    @DeleteMapping
    public ResponseEntity<Object> deleteSchemas(@RequestBody List<String> schemaIdList) {
        try {
            return ResponseEntity.ok(workProjectSeriesSchemaService.deleteSchemas(schemaIdList));
        } catch (DataIntegrityViolationException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("requestBody", schemaIdList);

            // Returning the error response with a 400 Bad Request status
            return ResponseEntity.badRequest().body(errorResponse);

        }
    }


    @PostMapping(value = "/assignments/by-party-id")
    public ResponseEntity<List<WorkSeriesBundleAssignmentDto>> getByPartyId(@RequestBody List<Long> partyIdList) {
        List<WorkSeriesBundleAssignmentDto> list = workProjectSeriesSchemaService.getByOrganizationId(partyIdList);
        return ResponseEntity.ok(list);
    }
    @PostMapping(value = "/assignments")
    public ResponseEntity<List<WorkSeriesBundleAssignmentDto>> postAssignments(@RequestBody List<LongLongTuple> deliveryList) {
        List<WorkSeriesBundleAssignmentDto> list = workProjectSeriesSchemaService.postAssignments(deliveryList);
        return ResponseEntity.ok(list);
    }
    @GetMapping(value = "/assignments/organizationType/{typeName}")
    public ResponseEntity<List<WorkSeriesBundleAssignmentDto>> postAssignments(@PathVariable String typeName) {
        List<WorkSeriesBundleAssignmentDto> list = workProjectSeriesSchemaService.getAssignmentsByOrgTypeName(typeName);
        return ResponseEntity.ok(list);
    }

    @PostMapping(value ="/bundles/schema-id-list")
    public ResponseEntity<List<WorkSeriesSchemaBundleLeanDto>> getByWorkProjectSeriesSchemaId(@RequestBody List<String> schemaIdList) {
        List<WorkSeriesSchemaBundleLeanDto> schemaBundleLeanDtos = workProjectSeriesSchemaService.getBundlesByWorkProjectSeriesSchemaId(schemaIdList);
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
