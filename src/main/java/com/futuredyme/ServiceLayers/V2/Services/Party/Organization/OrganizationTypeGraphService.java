package com.futuredyme.ServiceLayers.V2.Services.Party.Organization;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Organization.OrganizationTypeClosure;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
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
    protected GenericClosureService<OrganizationType> getGenericClosureService() {
        return null;
    }

    @Override
    protected Class<OrganizationType> getEntityClass() {
        return null;
    }

    @Override
    protected Class<OrganizationTypeClosure> getEntityClosureClass() {
        return null;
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
