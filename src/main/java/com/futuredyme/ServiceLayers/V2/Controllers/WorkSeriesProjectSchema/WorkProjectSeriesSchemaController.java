package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.Bespoke.SchoolYearPlanInitDto;
import com.futuredyme.Dto.DataSummaries.KnowledgeDomainWorkProjection;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.DataSummaries.WorkProjectSeriesProjection;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(WorkProjectSeriesSchemaController.WORK_PROJECT_SERIES_SCHEMA_URL)
public class WorkProjectSeriesSchemaController extends AbstractCrudControllerForCollections<
        WorkProjectSeriesSchema,
        WorkProjectSeriesSchemaDto,
        DeliveryAllocation,
        WorkTaskType,
        Long,
        DeliveryAllocationDto> {
    public static final String WORK_PROJECT_SERIES_SCHEMA_URL = ApiV2.API_V_2 + "/workProjectSeriesSchemas";

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    private final WorkProjectionService workProjectionService;

    public WorkProjectSeriesSchemaController(WorkProjectSeriesSchemaService workProjectSeriesSchemaService, WorkProjectionService workProjectionService) {
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.workProjectionService = workProjectionService;
    }



    @Override
    protected CollectionBatchService<WorkProjectSeriesSchema, DeliveryAllocation, WorkTaskType, Long, WorkProjectSeriesSchemaDto, DeliveryAllocationDto> getCollectionBatchService() {
        return workProjectSeriesSchemaService;
    }

    @GetMapping("/listByWorkTaskTypeId")
    public ResponseEntity<List<WorkProjectSeriesSchemaDto>> getWorkProjectSeriesSchemaByWorkTypeIdList(@RequestParam List<Long> id) {
        return AbstractCrudController.
                processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(workProjectSeriesSchemaService.getWorkProjectSeriesSchemasByWorkTaskTypeIdList(id)),
                        getLogger()
        );
    }

    @PostMapping("/createFromSchoolYearPlans")
    public ResponseEntity<List<WorkProjectSeriesSchemaDto>> createFromSchoolYearPlans(@RequestBody SchoolYearPlanInitDto schoolYearPlans) {
        return ResponseEntity.ok(workProjectSeriesSchemaService.createFromSchoolYearPlans(schoolYearPlans));
    }

    @GetMapping("/workProjectSeriesProjections")
    public ResponseEntity<List<WorkProjectSeriesProjection>> getWorkProjectSeriesProjections() {
        return ResponseEntity.ok(workProjectionService.getWorkSeriesProjectProjections());
    }

    @GetMapping("/knowledgeDomainWorkProjections")
    public ResponseEntity<List<KnowledgeDomainWorkProjection>> getKnowledgeDomainWorkProjections() {
        return ResponseEntity.ok(workProjectionService.getKnowledgeDomainWorkProjections());
    }


}
