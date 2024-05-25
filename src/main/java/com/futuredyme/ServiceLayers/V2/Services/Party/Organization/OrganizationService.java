package com.futuredyme.ServiceLayers.V2.Services.Party.Organization;

import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Dto.Generic.Utility.StringLongTuple;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesSchemaBundleRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSeriesBundleAssignmentService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class OrganizationService extends AbstractBaseWithTypeService<
        Organization, OrganizationDto, Long, OrganizationType, OrganizationTypeDto
        > {

    private final OrganizationRepository organizationRepository;

    private final WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository;

    private final WorkSeriesBundleAssignmentService workSeriesBundleAssignmentService;

    private final OrganizationTypeService organizationTypeService;

    public OrganizationService(OrganizationRepository organizationRepository, WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository, WorkSeriesBundleAssignmentService workSeriesBundleAssignmentService, OrganizationTypeService organizationTypeService) {
        this.organizationRepository = organizationRepository;
        this.workSeriesSchemaBundleRepository = workSeriesSchemaBundleRepository;
        this.workSeriesBundleAssignmentService = workSeriesBundleAssignmentService;
        this.organizationTypeService = organizationTypeService;
    }

    @Override
    protected JpaSpecificationExecutor<Organization> getSpecificationExecutor() {
        return organizationRepository;
    }

    @Override
    public JpaRepository<Organization, Long> getRepository() {
        return organizationRepository;
    }

    @Override
    protected TypeService<Organization, OrganizationType, OrganizationTypeDto> getTypeService() {
        return organizationTypeService;
    }

    @Override
    protected BiFunction<OrganizationType, OrganizationDto, Organization> getCreateEntityWithTypeAndDtoFunction() {
        return (type, dto) -> new Organization(dto.getName(), type);
    }

    @Override
    protected Function<OrganizationDto, OrganizationTypeDto> getTypeDtoFromDtoExtractor() {
        return OrganizationDto::getType;
    }

    @Override
    protected PatchFromDto<Organization, OrganizationDto> getPatchWithoutType() {
        return (organization, organizationDto) -> {
            organization.setName(organizationDto.getName());
            return organization;
        };

    }


    @Override
    protected PatchFromDto<Organization, OrganizationDto> getPuttingFunction() {
        return (organization, organizationDto) -> {
            OrganizationType organizationType = getTypeService().getOrCreateEntity(organizationDto.getType());
            organization.setName(organizationDto.getName());
            organization.setType(organizationType);

            // The WorkSeriesBundleAssignmentDto is now nested, so the updating must be handled here if present.
            Optional.ofNullable(organizationDto.getWorkSeriesBundleAssignment()).ifPresent(
                    workSeriesBundleAssignmentDto -> {
                        StringLongTuple bundleIdOrganizationIdTuple = new StringLongTuple(workSeriesBundleAssignmentDto.getWorkSeriesSchemaBundleId().toString(), organization.getId());
                        workSeriesBundleAssignmentService.postAssignments(List.of(bundleIdOrganizationIdTuple));
                    }
            );
            return organization;
        };
    }


}
