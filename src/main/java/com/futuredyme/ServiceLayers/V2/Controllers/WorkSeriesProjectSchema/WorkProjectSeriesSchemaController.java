package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.Bespoke.SchoolYearPlanInitDto;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(WorkProjectSeriesSchemaController.WORK_PROJECT_SERIES_SCHEMA_URL)
public class WorkProjectSeriesSchemaController extends AbstractCrudBatchController<
        WorkProjectSeriesSchema,
        WorkProjectSeriesSchemaDto,
        Long
        > {
    public static final String WORK_PROJECT_SERIES_SCHEMA_URL = ApiV2.API_V_2 + "/workProjectSeriesSchemas";

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;
    private final WorkProjectSeriesSchemaBatchService workProjectSeriesSchemaBatchService;

    public WorkProjectSeriesSchemaController(WorkProjectSeriesSchemaService workProjectSeriesSchemaService, WorkProjectSeriesSchemaBatchService workProjectSeriesSchemaBatchService) {
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.workProjectSeriesSchemaBatchService = workProjectSeriesSchemaBatchService;
    }

    @Override
    protected BaseService<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto, Long> getBaseService() {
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


    @Override
    protected BaseBatchService<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto, Long> getBatchingService() {
        return workProjectSeriesSchemaBatchService;
    }
}
