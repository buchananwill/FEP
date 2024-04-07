package com.futuredyme.ServiceLayers.V2.Controllers.Organization;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Organization.OrganizationTypeClosure;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.Organization.OrganizationTypeGraphService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations/types")
public class OrganizationTypeGraphController extends AbstractCrudControllerForGraphs<OrganizationType, OrganizationTypeDto, OrganizationTypeClosure> {

    private final OrganizationTypeGraphService organizationTypeService;

    public OrganizationTypeGraphController(OrganizationTypeGraphService organizationTypeService) {
        this.organizationTypeService = organizationTypeService;
    }

    @Override
    protected GraphService<OrganizationType, OrganizationTypeDto, OrganizationTypeClosure> getGraphService() {
        return organizationTypeService;
    }
}
