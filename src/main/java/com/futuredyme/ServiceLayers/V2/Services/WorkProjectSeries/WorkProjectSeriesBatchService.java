package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectSeriesDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class WorkProjectSeriesBatchService extends AbstractBatchService<WorkProjectSeries, WorkProjectSeriesDto, UUID> {

    private final WorkProjectSeriesService workProjectSeriesService;

    public WorkProjectSeriesBatchService(WorkProjectSeriesService workProjectSeriesService) {
        this.workProjectSeriesService = workProjectSeriesService;
    }

    @Override
    protected AbstractBaseService<WorkProjectSeries, WorkProjectSeriesDto, UUID> getAbstractBaseService() {
        return workProjectSeriesService;
    }
}
