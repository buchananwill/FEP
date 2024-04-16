package com.futuredyme.ServiceLayers.V2.Controllers.Party.Organization;

import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchWithTypeController;
import com.futuredyme.ServiceLayers.V2.Interfaces.*;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations")
public class OrganizationController extends AbstractCrudBatchWithTypeController<
        Organization,
        OrganizationDto,
        Long,
        OrganizationType,
        OrganizationTypeDto
        > {

    private static final Logger logger = LoggerFactory.getLogger(OrganizationController.class);

    private final OrganizationService organizationService;

    private final OrganizationBatchService organizationBatchService;

    private final OrganizationTypeService organizationTypeService;

    private final OrganizationTypeBatchService organizationTypeBatchService;

    public OrganizationController(OrganizationService organizationService, OrganizationBatchService organizationBatchService, OrganizationTypeService organizationTypeService, OrganizationTypeBatchService organizationTypeBatchService) {
        this.organizationService = organizationService;
        this.organizationBatchService = organizationBatchService;
        this.organizationTypeService = organizationTypeService;
        this.organizationTypeBatchService = organizationTypeBatchService;
    }


    @Override
    protected BaseWithTypeService<Organization, OrganizationDto, Long, OrganizationType, OrganizationTypeDto> getBaseWithTypeService() {
        return organizationService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected TypeService<Organization, OrganizationType, OrganizationTypeDto> getTypeService() {
        return organizationTypeService;
    }

    @Override
    protected BatchWithTypeService<Organization, OrganizationDto, Long, OrganizationType, OrganizationTypeDto> getBatchingService() {
        return organizationBatchService;
    }

    @Override
    protected BaseBatchService<OrganizationType, OrganizationTypeDto, Long> getTypeBatchingService() {
        return organizationTypeBatchService;
    }
}
