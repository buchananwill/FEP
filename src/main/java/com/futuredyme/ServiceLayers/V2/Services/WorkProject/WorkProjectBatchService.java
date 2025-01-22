package com.futuredyme.ServiceLayers.V2.Services.WorkProject;

import com.futuredyme.Dto.Generic.WorkProjectDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkProjectBatchService extends AbstractBatchService<WorkProject, WorkProjectDto> {

    private final com.futuredyme.ServiceLayers.V2.Services.WorkProject.WorkProjectService workProjectService;

    public WorkProjectBatchService(com.futuredyme.ServiceLayers.V2.Services.WorkProject.WorkProjectService workProjectService) {
        this.workProjectService = workProjectService;
    }

    @Override
    protected AbstractBaseService<WorkProject, WorkProjectDto> getAbstractBaseService() {
        return workProjectService;
    }
}
