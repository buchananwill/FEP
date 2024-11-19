package com.futuredyme.ServiceLayers.V2.Services.Party.Organization;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class OrganizationTypeBatchService extends AbstractBatchService<OrganizationType, OrganizationTypeDto> {

    private final OrganizationTypeService organizationTypeService;

    public OrganizationTypeBatchService(OrganizationTypeService organizationTypeService) {
        this.organizationTypeService = organizationTypeService;
    }

    @Override
    protected AbstractBaseService<OrganizationType, OrganizationTypeDto> getAbstractBaseService() {
        return organizationTypeService;
    }
}
