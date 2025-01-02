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

    public InitDataPipelineService(InitDataProcessor initDataProcessor, InitJsonTemplateRepository repository) {
        this.initDataProcessor = initDataProcessor;
        this.repository = repository;
    }


    // TODO: Handle scenario of template not found (and other sad pathways).
    @Async
    @Transactional
    public void processInitialization(Long templateId) {
        // Retrieve the entire pathway (ancestor to descendant)
        Comparator<InitJsonTemplate> templateComparator = (temp1, temp2) -> {
            if (temp1.getClosureManager().isNonSelfAncestorOf(temp2)) return -1;
            else if (temp2.getClosureManager().isNonSelfAncestorOf(temp1)) return 1;
            int i =  temp2.getClosuresAsParent().size() - temp1.getClosuresAsParent().size();
            if (i != 0) return i;
            else return Math.toIntExact(temp1.getId() - temp2.getId());
        };
        List<InitJsonTemplateDto> templates = null;
        try {
            templates = repository.findPathwayByTemplateId(templateId).stream().sorted(templateComparator).map(InitJsonTemplate::convertToDto).toList();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
        System.out.println(templates.size());

        // Process the templates
        initDataProcessor.process(templates);
    }
}
