package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Generic.Primary.OrganizationDto;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.Services.Generic.OrganizationsService;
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

    private final OrganizationsService organizationsService;

    public OrganizationController(OrganizationsService organizationsService) {
        this.organizationsService = organizationsService;
    }


    @Override
    protected BaseService<Organization, OrganizationDto, Long> getService() {
        return organizationsService;
    }

    @Override
    protected TypeService<Organization, OrganizationType, OrganizationTypeDto> getTypeService() {
        return null;
    }
}
