package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Generic.Primary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workProjectSeriesSchema")
public class WorkProjectSeriesSchemaController extends AbstractCrudControllerForCollections<
        WorkProjectSeriesSchema,
        WorkProjectSeriesSchemaDto,
        UUID,
        DeliveryAllocation,
        WorkTaskType,
        Long>{

    private static final Logger logger = LoggerFactory.getLogger(WorkProjectSeriesSchemaController.class);

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    public WorkProjectSeriesSchemaController(WorkProjectSeriesSchemaService workProjectSeriesSchemaService) {
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected CollectionBatchService<WorkProjectSeriesSchema, UUID, DeliveryAllocation, WorkTaskType, Long, WorkProjectSeriesSchemaDto> getCollectionBatchService() {
        return workProjectSeriesSchemaService;
    }
}
