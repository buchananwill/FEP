package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseServiceUUID;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchServiceUUID;
import org.springframework.stereotype.Service;

@Service
public class WorkProjectSeriesBatchService extends AbstractBatchServiceUUID<WorkProject, WorkProjectDto> {

    private final WorkProjectSeriesService workProjectSeriesService;

    public WorkProjectSeriesBatchService(WorkProjectSeriesService workProjectSeriesService) {
        this.workProjectSeriesService = workProjectSeriesService;
    }

    @Override
    protected AbstractBaseServiceUUID<WorkProject, WorkProjectDto> getAbstractBaseService() {
        return workProjectSeriesService;
    }
}
