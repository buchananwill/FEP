package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectSeriesDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseServiceUUID;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchServiceUUID;
import org.springframework.stereotype.Service;

@Service
public class WorkProjectSeriesBatchService extends AbstractBatchServiceUUID<WorkProjectSeries, WorkProjectSeriesDto> {

    private final WorkProjectSeriesService workProjectSeriesService;

    public WorkProjectSeriesBatchService(WorkProjectSeriesService workProjectSeriesService) {
        this.workProjectSeriesService = workProjectSeriesService;
    }

    @Override
    protected AbstractBaseServiceUUID<WorkProjectSeries, WorkProjectSeriesDto> getAbstractBaseService() {
        return workProjectSeriesService;
    }
}
