package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Metrics.TaskSourceCycleSubspanGroupMetric;
import com.futuredyme.Dto.TaskSourceCycleSubspanGroupMetricDto;
import com.futuredyme.ServiceLayers.Repositories.TaskSourceCycleSubspanGroupMetricRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;


@Service
public class TaskSourceCycleSubspanGroupMetricService extends AbstractBaseService<TaskSourceCycleSubspanGroupMetric, TaskSourceCycleSubspanGroupMetricDto> {

    private final TaskSourceCycleSubspanGroupMetricRepository taskSourceCycleSubspanGroupMetricRepository;

    public TaskSourceCycleSubspanGroupMetricService(TaskSourceCycleSubspanGroupMetricRepository taskSourceCycleSubspanGroupMetricRepository) {
        this.taskSourceCycleSubspanGroupMetricRepository = taskSourceCycleSubspanGroupMetricRepository;
    }

    @Override
    protected Function<TaskSourceCycleSubspanGroupMetricDto, TaskSourceCycleSubspanGroupMetric> getEntityCreationFunction() {
        throw new UnsupportedOperationException("Metrics are read only");
    }

    @Override
    protected PatchFromDto<TaskSourceCycleSubspanGroupMetric, TaskSourceCycleSubspanGroupMetricDto> getPatchingFunction() {
        throw new UnsupportedOperationException("Metrics are read only");
    }

    @Override
    protected JpaRepository<TaskSourceCycleSubspanGroupMetric, Long> getRepository() {
        return taskSourceCycleSubspanGroupMetricRepository;
    }

    @Override
    protected JpaSpecificationExecutor<TaskSourceCycleSubspanGroupMetric> getSpecificationExecutor() {
        return taskSourceCycleSubspanGroupMetricRepository;
    }




}
