package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeAssignmentDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkSchemaNodeAssignmentBatchService extends AbstractBatchService<WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto, Long> {

    private final WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService;

    public WorkSchemaNodeAssignmentBatchService(WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService) {
        super();
        this.workSchemaNodeAssignmentService = workSchemaNodeAssignmentService;
    }

    @Override
    protected AbstractBaseService<WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto, Long> getAbstractBaseService() {
        return workSchemaNodeAssignmentService;
    }
}
