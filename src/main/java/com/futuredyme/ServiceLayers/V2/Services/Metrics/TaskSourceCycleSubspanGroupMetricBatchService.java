package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Entities.Metrics.TaskSourceCycleSubspanGroupMetric;
import com.futuredyme.Dto.TaskSourceCycleSubspanGroupMetricDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class TaskSourceCycleSubspanGroupMetricBatchService extends AbstractBatchService<TaskSourceCycleSubspanGroupMetric, TaskSourceCycleSubspanGroupMetricDto> {

    private final TaskSourceCycleSubspanGroupMetricService taskSourceCycleSubspanGroupMetricService;

    public TaskSourceCycleSubspanGroupMetricBatchService(TaskSourceCycleSubspanGroupMetricService taskSourceCycleSubspanGroupMetricService) {
        this.taskSourceCycleSubspanGroupMetricService = taskSourceCycleSubspanGroupMetricService;
    }

    @Override
    protected AbstractBaseService<TaskSourceCycleSubspanGroupMetric, TaskSourceCycleSubspanGroupMetricDto> getAbstractBaseService() {
        return taskSourceCycleSubspanGroupMetricService;
    }
}
