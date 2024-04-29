package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.Bespoke.LessonAllocationInit;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(WorkProjectSeriesSchemaController.WORK_PROJECT_SERIES_SCHEMA_URL)
public class WorkProjectSeriesSchemaController extends AbstractCrudControllerForCollections<
        WorkProjectSeriesSchema,
        WorkProjectSeriesSchemaDto,
        UUID,
        DeliveryAllocation,
        WorkTaskType,
        Long,
        DeliveryAllocationDto> {

    private static final Logger logger = LoggerFactory.getLogger(WorkProjectSeriesSchemaController.class);
    public static final String WORK_PROJECT_SERIES_SCHEMA_URL = ApiV2.API_V_2 + "/workProjectSeriesSchemas";

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    public WorkProjectSeriesSchemaController(WorkProjectSeriesSchemaService workProjectSeriesSchemaService) {
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected CollectionBatchService<WorkProjectSeriesSchema, UUID, DeliveryAllocation, WorkTaskType, Long, WorkProjectSeriesSchemaDto, DeliveryAllocationDto> getCollectionBatchService() {
        return workProjectSeriesSchemaService;
    }

    @GetMapping("/listByWorkTaskTypeId")
    public ResponseEntity<?> getWorkProjectSeriesSchemaByWorkTypeIdList(@RequestParam List<Long> id) {
        return AbstractCrudController.
                processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(workProjectSeriesSchemaService.getWorkProjectSeriesSchemasByWorkTaskTypeIdList(id))
        );
    }

    @PostMapping("/createFromSchoolYearPlans")
    public ResponseEntity<?> createFromSchoolYearPlans(@RequestBody Map<Integer, Map<String, LessonAllocationInit>> schoolYearPlans) {
        return ResponseEntity.ok(workProjectSeriesSchemaService.createFromSchoolYearPlans(schoolYearPlans));
    }


}
