package com.futuredyme.ServiceLayers.V2.Controllers.ServiceCategory;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomainClosure;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.KnowledgeDomainGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/knowledgeDomains")
public class KnowledgeDomainGraphController extends AbstractCrudControllerForGraphs<KnowledgeDomain, KnowledgeDomainDto, KnowledgeDomainClosure> {

    private static final Logger logger = LoggerFactory.getLogger(KnowledgeDomainGraphController.class);

    private final KnowledgeDomainGraphService knowledgeDomainGraphService;

    public KnowledgeDomainGraphController(KnowledgeDomainGraphService knowledgeDomainGraphService) {
        super();
        this.knowledgeDomainGraphService = knowledgeDomainGraphService;
    }

    @Override
    protected GraphService<KnowledgeDomain, KnowledgeDomainDto, KnowledgeDomainClosure> getGraphService() {
        return knowledgeDomainGraphService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
