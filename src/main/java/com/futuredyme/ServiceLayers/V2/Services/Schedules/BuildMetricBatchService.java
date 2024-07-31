package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class BuildMetricBatchService extends AbstractBatchService<BuildMetric, BuildMetricDto, UUID> {

    private final BuildMetricService buildMetricService;

    @Override
    protected AbstractBaseService<BuildMetric, BuildMetricDto, UUID> getAbstractBaseService() {
        return buildMetricService;
    }

    public BuildMetricBatchService(BuildMetricService buildMetricService) {
        this.buildMetricService = buildMetricService;
    }
}
