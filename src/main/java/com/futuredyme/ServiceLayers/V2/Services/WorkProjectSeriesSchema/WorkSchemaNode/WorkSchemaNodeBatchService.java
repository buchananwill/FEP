package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkSchemaNodeBatchService extends AbstractBatchService<WorkSchemaNode, WorkSchemaNodeDto, Long> {

    private final WorkSchemaNodeService workSchemaNodeService;

    public WorkSchemaNodeBatchService(WorkSchemaNodeService workSchemaNodeService) {
        this.workSchemaNodeService = workSchemaNodeService;
    }

    @Override
    protected AbstractBaseService<WorkSchemaNode, WorkSchemaNodeDto, Long> getAbstractBaseService() {
        return workSchemaNodeService;
    }
}
