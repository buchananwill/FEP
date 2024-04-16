package com.futuredyme.ServiceLayers.V2.Controllers.Party.Roles;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeClosure;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ProviderRoleController.PROVIDER_ROLES_ENDPOINT + "/types")
public class ProviderRoleTypeGraphController extends AbstractCrudControllerForGraphs<
        ProviderRoleType,
        ProviderRoleTypeDto,
        ProviderRoleTypeClosure>{

    private final ProviderRoleTypeGraphService providerRoleTypeGraphService;

    private static final Logger logger = LoggerFactory.getLogger(ProviderRoleTypeGraphController.class);
    @Override
    protected GraphService<ProviderRoleType, ProviderRoleTypeDto, ProviderRoleTypeClosure> getGraphService() {
        return providerRoleTypeGraphService;
    }

    public ProviderRoleTypeGraphController(ProviderRoleTypeGraphService providerRoleTypeGraphService) {
        this.providerRoleTypeGraphService = providerRoleTypeGraphService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
