package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Generic.Primary.OrganizationDto;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.OrganizationTypeService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations")
public class OrganizationController extends AbstractCrudControllerWithType<
        Organization,
        OrganizationDto,
        Long,
        OrganizationType,
        OrganizationTypeDto
        > {

    private final OrganizationService organizationService;

    private final OrganizationTypeService organizationTypeService;

    public OrganizationController(OrganizationService organizationService, OrganizationTypeService organizationTypeService) {
        this.organizationService = organizationService;
        this.organizationTypeService = organizationTypeService;
    }


    @Override
    protected BaseService<Organization, OrganizationDto, Long> getService() {
        return organizationService;
    }

    @Override
    protected TypeService<Organization, OrganizationType, OrganizationTypeDto> getTypeService() {
        return organizationTypeService;
    }
}
