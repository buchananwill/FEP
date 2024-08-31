package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeDomainBatchService extends AbstractBatchService<KnowledgeDomain, KnowledgeDomainDto, Long> {

    private final KnowledgeDomainService knowledgeDomainService;

    public KnowledgeDomainBatchService(KnowledgeDomainService knowledgeDomainService) {
        this.knowledgeDomainService = knowledgeDomainService;
    }

    @Override
    protected AbstractBaseService<KnowledgeDomain, KnowledgeDomainDto, Long> getAbstractBaseService() {
        return knowledgeDomainService;
    }
}
