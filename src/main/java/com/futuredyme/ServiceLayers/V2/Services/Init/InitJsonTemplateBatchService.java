package com.futuredyme.ServiceLayers.V2.Services.Init;

import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Entities.Init.InitJsonTemplateDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class InitJsonTemplateBatchService extends AbstractBatchService<InitJsonTemplate, InitJsonTemplateDto, Long> {
    private final InitJsonTemplateService initJsonTemplateService;

    public InitJsonTemplateBatchService(InitJsonTemplateService initJsonTemplateService) {
        super();
        this.initJsonTemplateService = initJsonTemplateService;
    }

    @Override
    protected AbstractBaseService<InitJsonTemplate, InitJsonTemplateDto, Long> getAbstractBaseService() {
        return initJsonTemplateService;
    }
}
