package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.ServiceLayers.Repositories.InitJsonTemplateRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InitDataPipelineService {

    private final InitDataProcessor initDataProcessor;
    private final InitJsonTemplateRepository repository;

    public InitDataPipelineService(InitDataProcessor initDataProcessor, InitJsonTemplateRepository repository) {
        this.initDataProcessor = initDataProcessor;
        this.repository = repository;
    }


    // TODO: Handle scenario of template not found (and other sad pathways).
    public void processInitialization(Long templateId) {
        // Retrieve the entire pathway (ancestor to descendant)
        List<InitJsonTemplate> templates = repository.findPathwayByTemplateId(templateId);

        // Process the templates
        initDataProcessor.process(templates);
    }
}
