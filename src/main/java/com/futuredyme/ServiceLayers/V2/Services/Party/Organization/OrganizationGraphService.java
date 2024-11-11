package com.futuredyme.ServiceLayers.V2.Services.Party.Organization;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRelationshipRepository;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrganizationGraphService extends AbstractGraphService<Organization, OrganizationDto, OrganizationRelationship> {

    private final OrganizationService organizationService;

    private final GenericClosureService<Organization, OrganizationRelationship> genericClosureService;

    private final OrganizationBatchService organizationBatchService;

    private final OrganizationRelationshipRepository organizationRelationshipRepository;

    @Override
    protected Class<Organization> getEntityClass() {
        return Organization.class;
    }

    @Override
    protected Class<OrganizationRelationship> getEntityClosureClass() {
        return OrganizationRelationship.class;
    }

    @Override
    protected GenericClosureService<Organization, OrganizationRelationship> getGenericClosureService() {
        return genericClosureService;
    }

    public OrganizationGraphService(OrganizationService organizationService, OrganizationBatchService organizationBatchService, OrganizationTypeRepository organizationTypeRepository, GenericClosureService<Organization, OrganizationRelationship> genericClosureService, OrganizationRelationshipRepository organizationRelationshipRepository) {
        this.organizationService = organizationService;
        this.organizationBatchService = organizationBatchService;
        this.genericClosureService = genericClosureService;
        this.organizationRelationshipRepository = organizationRelationshipRepository;
    }

    @Override
    protected AbstractBaseService<Organization, OrganizationDto, Long> getBaseService() {
        return organizationService;
    }

    @Override
    protected AbstractBatchService<Organization, OrganizationDto, Long> getBatchingService() {
        return organizationBatchService;
    }

    @Override
    protected JpaRepository<OrganizationRelationship, Long> getClosureRepository() {
        return organizationRelationshipRepository;
    }

    @Transactional
    public GraphDto<OrganizationDto> getGraphByOrgTypeId(Long organizationTypeId) {
        List<Organization> withTypeSpecification = organizationBatchService.getWithTypeSpecification(organizationTypeId);
        return getGraphDtoFromEntityList(withTypeSpecification);
    }
}
