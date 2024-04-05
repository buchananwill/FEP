package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Organization.OrganizationTypeClosure;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeClosureRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class OrganizationTypeGraphService extends AbstractGraphService<OrganizationType, OrganizationTypeDto, OrganizationTypeClosure> {

    private final OrganizationTypeClosureRepository organizationTypeClosureRepository;

    private final OrganizationTypeService organizationTypeService;

    private final OrganizationTypeBatchService organizationTypeBatchService;

    public OrganizationTypeGraphService(OrganizationTypeClosureRepository organizationTypeClosureRepository, OrganizationTypeService organizationTypeService, OrganizationTypeBatchService organizationTypeBatchService) {
        this.organizationTypeClosureRepository = organizationTypeClosureRepository;
        this.organizationTypeService = organizationTypeService;
        this.organizationTypeBatchService = organizationTypeBatchService;
    }

    @Override
    protected AbstractBaseService<OrganizationType, OrganizationTypeDto, Long> getBaseService() {
        return organizationTypeService;
    }

    @Override
    protected AbstractBatchService<OrganizationType, OrganizationTypeDto, Long> getBatchingService() {
        return organizationTypeBatchService;
    }

    @Override
    protected JpaRepository<OrganizationTypeClosure, Long> getClosureRepository() {
        return organizationTypeClosureRepository;
    }
}
