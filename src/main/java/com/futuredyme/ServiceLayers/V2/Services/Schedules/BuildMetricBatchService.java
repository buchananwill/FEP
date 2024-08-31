package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class BuildMetricBatchService extends AbstractBatchService<BuildMetric, BuildMetricDto, Long> {

    private final BuildMetricService buildMetricService;

    @Override
    protected AbstractBaseService<BuildMetric, BuildMetricDto, Long> getAbstractBaseService() {
        return buildMetricService;
    }

    public BuildMetricBatchService(BuildMetricService buildMetricService) {
        this.buildMetricService = buildMetricService;
    }
}
