package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategory;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategoryDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkTaskTypeNameBatchService extends AbstractBatchService<WorkTypeCategory, WorkTypeCategoryDto> {
    private final WorkTaskTypeNameService workTaskTypeNameService;

    public WorkTaskTypeNameBatchService(WorkTaskTypeNameService workTaskTypeNameService) {
        super();
        this.workTaskTypeNameService = workTaskTypeNameService;
    }

    @Override
    protected AbstractBaseService<WorkTypeCategory, WorkTypeCategoryDto> getAbstractBaseService() {
        return workTaskTypeNameService;
    }
}
