package com.futuredyme.ServiceLayers.V2.Controllers.Organization;

import com.futuredyme.Dto.Generic.Primary.OrganizationDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.Organization.OrganizationGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations")
public class OrganizationGraphController extends AbstractCrudControllerForGraphs<Organization, OrganizationDto, OrganizationRelationship> {

    private static final Logger logger = LoggerFactory.getLogger(OrganizationGraphController.class);

    @Override
    protected Logger getLogger() {
        return logger;
    }

    private final OrganizationGraphService organizationsService;

    public OrganizationGraphController(OrganizationGraphService organizationService) {
        this.organizationsService = organizationService;
    }

    @Override
    protected GraphService<Organization, OrganizationDto, OrganizationRelationship> getGraphService() {
        return organizationsService;
    }
}
