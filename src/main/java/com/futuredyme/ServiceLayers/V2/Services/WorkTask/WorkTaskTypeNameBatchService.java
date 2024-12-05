package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeName;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkTaskTypeNameBatchService extends AbstractBatchService<WorkTaskTypeName, WorkTaskTypeNameDto> {
    private final WorkTaskTypeNameService workTaskTypeNameService;

    public WorkTaskTypeNameBatchService(WorkTaskTypeNameService workTaskTypeNameService) {
        super();
        this.workTaskTypeNameService = workTaskTypeNameService;
    }

    @Override
    protected AbstractBaseService<WorkTaskTypeName, WorkTaskTypeNameDto> getAbstractBaseService() {
        return workTaskTypeNameService;
    }
}
