package com.futuredyme.ServiceLayers.V2.Controllers.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesBatchService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(ApiV2.API_V_2 + "/knowledgeLevelSeries")
@RestController
public class knowledgeLevelSeriesController extends AbstractCrudBatchController<KnowledgeLevelSeries, KnowledgeLevelSeriesDto, Long> {

    private final KnowledgeLevelSeriesBatchService knowledgeLevelSeriesBatchService;

    private static final Logger logger = LoggerFactory.getLogger(knowledgeLevelSeriesController.class);

    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;

    public knowledgeLevelSeriesController(KnowledgeLevelSeriesBatchService knowledgeLevelSeriesBatchService, KnowledgeLevelSeriesService knowledgeLevelSeriesService) {
        this.knowledgeLevelSeriesBatchService = knowledgeLevelSeriesBatchService;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
    }

    @Override
    protected BaseService<KnowledgeLevelSeries, KnowledgeLevelSeriesDto, Long> getBaseService() {
        return knowledgeLevelSeriesService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BaseBatchService<KnowledgeLevelSeries, KnowledgeLevelSeriesDto, Long> getBatchingService() {
        return knowledgeLevelSeriesBatchService;
    }
}
