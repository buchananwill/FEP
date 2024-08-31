package com.futuredyme.ServiceLayers.V2.Controllers.Schedules;

import com.futuredyme.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.BuildMetricBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.BuildMetricService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/schedule/buildMetric")
public class BuildMetricController extends AbstractCrudBatchController<BuildMetric, BuildMetricDto, Long> {

    private final BuildMetricService buildMetricService;
    private final BuildMetricBatchService buildMetricBatchService;
    private final Logger logger = LoggerFactory.getLogger(BuildMetricController.class);

    @Override
    protected Logger getLogger() {
        return logger;
    }

    public BuildMetricController(BuildMetricService buildMetricService, BuildMetricBatchService buildMetricBatchService) {
        this.buildMetricService = buildMetricService;
        this.buildMetricBatchService = buildMetricBatchService;
    }

    @Override
    protected BaseBatchService<BuildMetric, BuildMetricDto, Long> getBatchingService() {
        return buildMetricBatchService;
    }

    @Override
    protected BaseService<BuildMetric, BuildMetricDto, Long> getBaseService() {
        return buildMetricService;
    }



}
