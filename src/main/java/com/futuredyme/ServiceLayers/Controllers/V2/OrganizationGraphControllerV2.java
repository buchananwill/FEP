package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Generic.Primary.OrganizationDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.ServiceLayers.Services.Generic.OrganizationsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations")
public class OrganizationGraphControllerV2 extends AbstractCrudControllerForGraphs<Organization, OrganizationDto, OrganizationRelationship> {

    private final OrganizationsService organizationsService;

    public OrganizationGraphControllerV2(OrganizationsService organizationsService) {
        this.organizationsService = organizationsService;
    }

    @Override
    protected GraphService<Organization, OrganizationDto, OrganizationRelationship> getService() {
        return organizationsService;
    }
}
