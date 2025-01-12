package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Entities.Metrics.TaskSourceCycleSubspanGroupMetric;
import com.futuredyme.Dto.WorkProjectSeriesMetricDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkProjectSeriesMetricBatchService extends AbstractBatchService<TaskSourceCycleSubspanGroupMetric, WorkProjectSeriesMetricDto> {

    private final WorkProjectSeriesMetricService workProjectSeriesMetricService;

    public WorkProjectSeriesMetricBatchService(WorkProjectSeriesMetricService workProjectSeriesMetricService) {
        this.workProjectSeriesMetricService = workProjectSeriesMetricService;
    }

    @Override
    protected AbstractBaseService<TaskSourceCycleSubspanGroupMetric, WorkProjectSeriesMetricDto> getAbstractBaseService() {
        return workProjectSeriesMetricService;
    }
}
