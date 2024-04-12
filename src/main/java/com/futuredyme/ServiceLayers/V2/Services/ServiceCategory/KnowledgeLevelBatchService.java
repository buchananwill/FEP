package com.futuredyme.ServiceLayers.V2.Services.ServiceCategory;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeLevelBatchService extends AbstractBatchService<KnowledgeLevel, KnowledgeLevelDto, Long> {

    private final KnowledgeLevelService knowledgeLevelService;

    public KnowledgeLevelBatchService(KnowledgeLevelService knowledgeLevelService) {
        this.knowledgeLevelService = knowledgeLevelService;
    }

    @Override
    protected AbstractBaseService<KnowledgeLevel, KnowledgeLevelDto, Long> getAbstractBaseService() {
        return knowledgeLevelService;
    }
}
