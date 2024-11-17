package com.futuredyme.ServiceLayers.V2.Controllers.Init;

import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Entities.Init.InitJsonTemplateDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.Init.InitJsonTemplateBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Init.InitJsonTemplateService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/initTemplates")
public class InitJsonTemplateController extends AbstractCrudBatchController<InitJsonTemplate, InitJsonTemplateDto, Long> {
    private final InitJsonTemplateBatchService initJsonTemplateBatchService;
    private final InitJsonTemplateService initJsonTemplateService;

    public InitJsonTemplateController(InitJsonTemplateBatchService initJsonTemplateBatchService, InitJsonTemplateService initJsonTemplateService) {
        super();
        this.initJsonTemplateBatchService = initJsonTemplateBatchService;
        this.initJsonTemplateService = initJsonTemplateService;
    }

    @Override
    protected BaseBatchService<InitJsonTemplate, InitJsonTemplateDto, Long> getBatchingService() {
        return initJsonTemplateBatchService;
    }

    @Override
    protected BaseService<InitJsonTemplate, InitJsonTemplateDto, Long> getBaseService() {
        return initJsonTemplateService;
    }
}
