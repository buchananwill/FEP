package com.futuredyme.ServiceLayers.V2.Services.Organization;

import com.futuredyme.Dto.Generic.Primary.OrganizationDto;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchWithTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.function.BiConsumer;
import java.util.function.Function;

@Service
public class OrganizationBatchService extends AbstractBatchWithTypeService<
        Organization,
        OrganizationDto,
        Long,
        OrganizationType,
        OrganizationTypeDto
        > {

    private final OrganizationService organizationService;

    private final OrganizationTypeBatchService organizationTypeBatchService;

    public OrganizationBatchService(OrganizationService organizationService, OrganizationTypeBatchService organizationTypeBatchService) {
        this.organizationService = organizationService;
        this.organizationTypeBatchService = organizationTypeBatchService;
    }

    @Override
    protected AbstractBaseWithTypeService<Organization, OrganizationDto, Long, OrganizationType, OrganizationTypeDto> getBaseWithTypeService() {
        return organizationService;
    }

    @Override
    protected AbstractBatchService<OrganizationType, OrganizationTypeDto, Long> getBatchServiceForType() {
        return organizationTypeBatchService;
    }

    

    @Override
    protected Function<OrganizationDto, OrganizationTypeDto> getTypeDtoAccessor() {
        return OrganizationDto::getType;
    }

    @Override
    protected BiConsumer<Organization, OrganizationType> getEntityTypeSetter() {
        return (Organization::setType);
    }

    @Override
    protected AbstractBaseService<Organization, OrganizationDto, Long> getAbstractBaseService() {
        return organizationService;
    }

}
