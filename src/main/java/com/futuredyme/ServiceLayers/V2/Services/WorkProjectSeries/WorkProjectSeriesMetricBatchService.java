package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetricDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkProjectSeriesMetricBatchService extends AbstractBatchService<WorkProjectSeriesMetric, WorkProjectSeriesMetricDto, Long> {

    private final WorkProjectSeriesMetricService workProjectSeriesMetricService;

    public WorkProjectSeriesMetricBatchService(WorkProjectSeriesMetricService workProjectSeriesMetricService) {
        this.workProjectSeriesMetricService = workProjectSeriesMetricService;
    }

    @Override
    protected AbstractBaseService<WorkProjectSeriesMetric, WorkProjectSeriesMetricDto, Long> getAbstractBaseService() {
        return workProjectSeriesMetricService;
    }
}
