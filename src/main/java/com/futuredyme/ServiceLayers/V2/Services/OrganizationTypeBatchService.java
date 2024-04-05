package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import org.springframework.stereotype.Service;

@Service
public class OrganizationTypeBatchService extends AbstractBatchService<OrganizationType, OrganizationTypeDto, Long> {

    private final OrganizationTypeService organizationTypeService;

    public OrganizationTypeBatchService(OrganizationTypeService organizationTypeService) {
        this.organizationTypeService = organizationTypeService;
    }

    @Override
    AbstractBaseService<OrganizationType, OrganizationTypeDto, Long> getAbstractBaseService() {
        return organizationTypeService;
    }
}
