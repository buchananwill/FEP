package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.Generic.Primary.WorkSeriesSchemaBundleDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItemDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSeriesSchemaBundleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(WorkProjectSeriesSchemaController.WORK_PROJECT_SERIES_SCHEMA_URL + "/bundles")
public class WorkSeriesSchemaBundleController extends AbstractCrudControllerForCollections<WorkSeriesSchemaBundle, WorkSeriesSchemaBundleDto, Long, WorkSeriesBundleItem, WorkProjectSeriesSchema, UUID, WorkSeriesBundleItemDto> {
    private final WorkSeriesSchemaBundleService workSeriesSchemaBundleService;

    private static final Logger logger = LoggerFactory.getLogger(WorkSeriesSchemaBundleController.class);

    public WorkSeriesSchemaBundleController(WorkSeriesSchemaBundleService workSeriesSchemaBundleService) {
        this.workSeriesSchemaBundleService = workSeriesSchemaBundleService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected CollectionBatchService<WorkSeriesSchemaBundle, Long, WorkSeriesBundleItem, WorkProjectSeriesSchema, UUID, WorkSeriesSchemaBundleDto, WorkSeriesBundleItemDto> getCollectionBatchService() {
        return workSeriesSchemaBundleService;
    }

    @PostMapping(value = "/withItemSchemaIdInList")
    public ResponseEntity<?> getBundlesWithSchemasInSchemaIdList(@RequestBody List<UUID> id) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workSeriesSchemaBundleService.getBundlesByItemSchemaIdList(id)),
                getLogger()
        );
    }

}
