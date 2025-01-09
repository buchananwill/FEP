package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.futuredyme.Dto.InitJsonTemplateDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;

@Service
public class InitDataPipelineService {

    private static final Logger log = LoggerFactory.getLogger(InitDataPipelineService.class);
    private final InitDataProcessor initDataProcessor;
    private final InitJsonTemplatePathwayHelper initJsonTemplatePathwayHelper;

    public InitDataPipelineService(InitDataProcessor initDataProcessor, InitJsonTemplatePathwayHelper initJsonTemplatePathwayHelper) {
        this.initDataProcessor = initDataProcessor;
        this.initJsonTemplatePathwayHelper = initJsonTemplatePathwayHelper;
    }


    // TODO: Handle scenario of template not found (and other sad pathways).
    @Async
    public void processInitialization(Long templateId, Consumer<Long> onSuccessConsumeEachTemplateId) {
        List<InitJsonTemplateDto> templates = initJsonTemplatePathwayHelper.getTopologicallySortedPathway(templateId);

        // Process the templates
        initDataProcessor.process(templates, onSuccessConsumeEachTemplateId);
    }
}
