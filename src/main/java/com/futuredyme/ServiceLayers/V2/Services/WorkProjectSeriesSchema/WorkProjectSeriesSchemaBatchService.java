package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkProjectSeriesSchemaBatchService extends AbstractBatchService<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto, Long> {
    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    public WorkProjectSeriesSchemaBatchService(WorkProjectSeriesSchemaService workProjectSeriesSchemaService) {
        super();
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
    }

    @Override
    protected AbstractBaseService<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto, Long> getAbstractBaseService() {
        return workProjectSeriesSchemaService;
    }
}
