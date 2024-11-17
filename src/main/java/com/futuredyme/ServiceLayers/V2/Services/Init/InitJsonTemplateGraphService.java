package com.futuredyme.ServiceLayers.V2.Services.Init;

import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Entities.Init.InitJsonTemplateClosure;
import com.futuredyme.Entities.Init.InitJsonTemplateDto;
import com.futuredyme.ServiceLayers.Repositories.InitJsonTemplateClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class InitJsonTemplateGraphService extends AbstractGraphService<InitJsonTemplate, InitJsonTemplateDto, InitJsonTemplateClosure> {
    private final GenericClosureService<InitJsonTemplate, InitJsonTemplateClosure> genericClosureService;
    private final InitJsonTemplateService initJsonTemplateService;
    private final InitJsonTemplateBatchService initJsonTemplateBatchService;
    private final InitJsonTemplateClosureRepository initJsonTemplateClosureRepository;

    public InitJsonTemplateGraphService(GenericClosureService<InitJsonTemplate, InitJsonTemplateClosure> genericClosureService, InitJsonTemplateService initJsonTemplateService, InitJsonTemplateBatchService initJsonTemplateBatchService,
                                        InitJsonTemplateClosureRepository initJsonTemplateClosureRepository) {
        super();
        this.genericClosureService = genericClosureService;
        this.initJsonTemplateService = initJsonTemplateService;
        this.initJsonTemplateBatchService = initJsonTemplateBatchService;
        this.initJsonTemplateClosureRepository = initJsonTemplateClosureRepository;
    }

    @Override
    protected Class<InitJsonTemplate> getEntityClass() {
        return InitJsonTemplate.class;
    }

    @Override
    protected Class<InitJsonTemplateClosure> getEntityClosureClass() {
        return InitJsonTemplateClosure.class;
    }

    @Override
    protected GenericClosureService<InitJsonTemplate, InitJsonTemplateClosure> getGenericClosureService() {
        return genericClosureService;
    }

    @Override
    protected AbstractBaseService<InitJsonTemplate, InitJsonTemplateDto, Long> getBaseService() {
        return initJsonTemplateService;
    }

    @Override
    protected AbstractBatchService<InitJsonTemplate, InitJsonTemplateDto, Long> getBatchingService() {
        return initJsonTemplateBatchService;
    }

    @Override
    protected JpaRepository<InitJsonTemplateClosure, Long> getClosureRepository() {
        return initJsonTemplateClosureRepository;
    }
}
