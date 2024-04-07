package com.futuredyme.ServiceLayers.V2.Controllers.Organization;

import com.futuredyme.Dto.Generic.Primary.OrganizationDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.Organization.OrganizationGraphService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations")
public class OrganizationGraphController extends AbstractCrudControllerForGraphs<Organization, OrganizationDto, OrganizationRelationship> {

    private final OrganizationGraphService organizationsService;

    public OrganizationGraphController(OrganizationGraphService organizationService) {
        this.organizationsService = organizationService;
    }

    @Override
    protected GraphService<Organization, OrganizationDto, OrganizationRelationship> getGraphService() {
        return organizationsService;
    }
}
