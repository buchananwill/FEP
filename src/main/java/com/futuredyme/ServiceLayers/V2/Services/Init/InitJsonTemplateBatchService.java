package com.futuredyme.ServiceLayers.V2.Services.Init;

import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Dto.InitJsonTemplateDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class InitJsonTemplateBatchService extends AbstractBatchService<InitJsonTemplate, InitJsonTemplateDto> {
    private final InitJsonTemplateService initJsonTemplateService;

    public InitJsonTemplateBatchService(InitJsonTemplateService initJsonTemplateService) {
        super();
        this.initJsonTemplateService = initJsonTemplateService;
    }

    @Override
    protected AbstractBaseService<InitJsonTemplate, InitJsonTemplateDto> getAbstractBaseService() {
        return initJsonTemplateService;
    }
}
