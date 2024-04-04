package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Organization.OrganizationTypeClosure;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations/types")
public class OrganizationTypeGraphController extends AbstractCrudControllerForGraphs<OrganizationType, OrganizationTypeDto, OrganizationTypeClosure> {

    private final OrganizationTypeService organizationTypeService;

    public OrganizationTypeGraphController(OrganizationTypeService organizationTypeService) {
        this.organizationTypeService = organizationTypeService;
    }

    @Override
    protected GraphService<OrganizationType, OrganizationTypeDto, OrganizationTypeClosure> getService() {
        return organizationTypeService;
    }
}
