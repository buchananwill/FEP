package com.futuredyme.ServiceLayers.V2.Services.WorkSchema;

import com.futuredyme.Dto.Generic.Secondary.WorkSchemaDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkSchemaBatchService extends AbstractBatchService<WorkSchema, WorkSchemaDto> {
    private final WorkSchemaService workSchemaService;

    public WorkSchemaBatchService(WorkSchemaService workSchemaService) {
        super();
        this.workSchemaService = workSchemaService;
    }

    @Override
    protected AbstractBaseService<WorkSchema, WorkSchemaDto> getAbstractBaseService() {
        return workSchemaService;
    }
}
