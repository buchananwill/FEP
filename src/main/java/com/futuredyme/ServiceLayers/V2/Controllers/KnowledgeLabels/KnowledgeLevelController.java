package com.futuredyme.ServiceLayers.V2.Controllers.KnowledgeLabels;


import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelBatchService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(ApiV2.API_V_2 + "/serviceCategories/knowledgeLevels")
@RestController
public class KnowledgeLevelController extends AbstractCrudBatchController<KnowledgeLevel, KnowledgeLevelDto, Long> {

    private final KnowledgeLevelService knowledgeLevelService;

    private final KnowledgeLevelBatchService knowledgeLevelBatchService;

    private static final Logger logger = LoggerFactory.getLogger(KnowledgeLevelController.class);

    public KnowledgeLevelController(KnowledgeLevelService knowledgeLevelService, KnowledgeLevelBatchService knowledgeLevelBatchService) {
        this.knowledgeLevelService = knowledgeLevelService;
        this.knowledgeLevelBatchService = knowledgeLevelBatchService;
    }

    @Override
    protected BaseBatchService<KnowledgeLevel, KnowledgeLevelDto, Long> getBatchingService() {
        return knowledgeLevelBatchService;
    }

    @Override
    protected BaseService<KnowledgeLevel, KnowledgeLevelDto, Long> getBaseService() {
        return knowledgeLevelService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
