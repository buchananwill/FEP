package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomainClosure;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomainClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeDomainGraphService extends AbstractGraphService<
        KnowledgeDomain,
        KnowledgeDomainDto,
        KnowledgeDomainClosure
        > {

    private final GenericClosureService<KnowledgeDomain, KnowledgeDomainClosure> knowledgeDomainGenericClosureService;
    private final KnowledgeDomainService knowledgeDomainService;
    private final KnowledgeDomainBatchService knowledgeDomainBatchService;
    private final KnowledgeDomainClosureRepository knowledgeDomainClosureRepository;

    public KnowledgeDomainGraphService(GenericClosureService<KnowledgeDomain, KnowledgeDomainClosure> knowledgeDomainGenericClosureService, KnowledgeDomainService knowledgeDomainService, KnowledgeDomainBatchService knowledgeDomainBatchService,
                                       KnowledgeDomainClosureRepository knowledgeDomainClosureRepository) {
        this.knowledgeDomainGenericClosureService = knowledgeDomainGenericClosureService;
        this.knowledgeDomainService = knowledgeDomainService;
        this.knowledgeDomainBatchService = knowledgeDomainBatchService;
        this.knowledgeDomainClosureRepository = knowledgeDomainClosureRepository;
    }

    @Override
    protected GenericClosureService<KnowledgeDomain, KnowledgeDomainClosure> getGenericClosureService() {
        return knowledgeDomainGenericClosureService;
    }

    @Override
    protected Class<KnowledgeDomain> getEntityClass() {
        return KnowledgeDomain.class;
    }

    @Override
    protected Class<KnowledgeDomainClosure> getEntityClosureClass() {
        return KnowledgeDomainClosure.class;
    }

    @Override
    protected AbstractBaseService<KnowledgeDomain, KnowledgeDomainDto, Long> getBaseService() {
        return knowledgeDomainService;
    }

    @Override
    protected AbstractBatchService<KnowledgeDomain, KnowledgeDomainDto, Long> getBatchingService() {
        return knowledgeDomainBatchService;
    }

    @Override
    protected JpaRepository<KnowledgeDomainClosure, Long> getClosureRepository() {
        return knowledgeDomainClosureRepository;
    }
}
