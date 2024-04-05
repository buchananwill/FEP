package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Generic.Primary.OrganizationDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.Services.Generic.OrganizationsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations")
public class OrganizationGraphController extends AbstractCrudControllerForGraphs<Organization, OrganizationDto, OrganizationRelationship> {

    private final OrganizationsService organizationsService;

    public OrganizationGraphController(OrganizationsService organizationsService) {
        this.organizationsService = organizationsService;
    }

    @Override
    protected GraphService<Organization, OrganizationDto, OrganizationRelationship> getGraphService() {
        return organizationsService;
    }
}
