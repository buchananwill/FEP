package com.futuredyme.ServiceLayers.V2.Controllers.Party.Organization;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Organization.OrganizationTypeClosure;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations/types")
public class OrganizationTypeGraphController extends AbstractCrudControllerForGraphs<OrganizationType, OrganizationTypeDto, OrganizationTypeClosure> {

    private static final Logger logger = LoggerFactory.getLogger(OrganizationGraphController.class);

    @Override
    protected Logger getLogger() {
        return logger;
    }

    private final OrganizationTypeGraphService organizationTypeService;

    public OrganizationTypeGraphController(OrganizationTypeGraphService organizationTypeService) {
        this.organizationTypeService = organizationTypeService;
    }

    @Override
    protected GraphService<OrganizationType, OrganizationTypeDto, OrganizationTypeClosure> getGraphService() {
        return organizationTypeService;
    }
}
