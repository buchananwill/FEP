package com.futuredyme.ServiceLayers.V2.Controllers.Init;

import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Entities.Init.InitJsonTemplateClosure;
import com.futuredyme.Entities.Init.InitJsonTemplateDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.Init.InitJsonTemplateGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/initTemplates")
public class InitJsonTemplateGraphController extends AbstractCrudControllerForGraphs<InitJsonTemplate, InitJsonTemplateDto, InitJsonTemplateClosure> {
    private static final Logger logger = LoggerFactory.getLogger(InitJsonTemplateGraphController.class);
    private final InitJsonTemplateGraphService initJsonTemplateGraphService;

    public InitJsonTemplateGraphController(InitJsonTemplateGraphService initJsonTemplateGraphService) {
        super();
        this.initJsonTemplateGraphService = initJsonTemplateGraphService;
    }

    @Override
    protected GraphService<InitJsonTemplate, InitJsonTemplateDto, InitJsonTemplateClosure> getGraphService() {
        return initJsonTemplateGraphService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
