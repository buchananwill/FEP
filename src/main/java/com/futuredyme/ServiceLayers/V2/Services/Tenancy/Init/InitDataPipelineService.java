package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.futuredyme.Dto.InitJsonTemplateDto;
import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.ServiceLayers.Repositories.InitJsonTemplateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class InitDataPipelineService {

    private static final Logger log = LoggerFactory.getLogger(InitDataPipelineService.class);
    private final InitDataProcessor initDataProcessor;
    private final InitJsonTemplateRepository repository;
    private final InitJsonTemplatePathwayHelper initJsonTemplatePathwayHelper;

    public InitDataPipelineService(InitDataProcessor initDataProcessor, InitJsonTemplateRepository repository, InitJsonTemplatePathwayHelper initJsonTemplatePathwayHelper) {
        this.initDataProcessor = initDataProcessor;
        this.repository = repository;
        this.initJsonTemplatePathwayHelper = initJsonTemplatePathwayHelper;
    }


    // TODO: Handle scenario of template not found (and other sad pathways).
    @Async
    public void processInitialization(Long templateId) {


        List<InitJsonTemplateDto> templates = initJsonTemplatePathwayHelper.getTopologicallySortedPathway(templateId);

        // Process the templates
        initDataProcessor.process(templates);
    }
}
