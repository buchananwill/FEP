package com.futuredyme.ServiceLayers.V2.Services.Party.Organization;

import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNodeAssignmentService;
import jakarta.transaction.Transactional;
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



    private final WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService;

    private final OrganizationTypeService organizationTypeService;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;

    public OrganizationService(OrganizationRepository organizationRepository, WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService, OrganizationTypeService organizationTypeService,
                               WorkSchemaNodeRepository workSchemaNodeRepository) {
        this.organizationRepository = organizationRepository;

        this.workSchemaNodeAssignmentService = workSchemaNodeAssignmentService;
        this.organizationTypeService = organizationTypeService;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
    }

    @Override
    public JpaRepository<Organization, Long> getRepository() {
        return organizationRepository;
    }

    @Override
    protected JpaSpecificationExecutor<Organization> getSpecificationExecutor() {
        return organizationRepository;
    }

    @Override
    protected TypeService<Organization, OrganizationType, OrganizationTypeDto> getTypeService() {
        return organizationTypeService;
    }

    @Override
    protected BiFunction<OrganizationType, OrganizationDto, Organization> getCreateEntityWithTypeAndDtoFunction() {
        return (type, dto) -> {
            Organization organization = new Organization(dto.getName(), type);
            // If present, the assignment entity must be instantiated even if the assignment itself is null.
            Optional.ofNullable(dto.getWorkSeriesBundleAssignment())
                    .ifPresent(assignmentDto -> {
                        WorkSchemaNode workSeriesSchemaBundle = Optional.ofNullable(assignmentDto.getWorkSchemaNodeId())
                                .flatMap(workSchemaNodeRepository::findById).orElse(null);
                        new WorkSchemaNodeAssignment(organization, workSeriesSchemaBundle);
                    });
            return organization;
        };
    }

    @Override
    protected Function<OrganizationDto, OrganizationTypeDto> getTypeDtoFromDtoExtractor() {
        return OrganizationDto::getType;
    }

    @Override
    protected PatchFromDto<Organization, OrganizationDto> getPatchWithoutType() {
        return (organization, organizationDto) -> {
            organization.setName(organizationDto.getName());
            updateAssignment(organization, organizationDto);
            return organization;
        };

    }


    @Override
    protected PatchFromDto<Organization, OrganizationDto> getPatchingFunction() {
        return (organization, organizationDto) -> {
            OrganizationType organizationType = getTypeService().getOrCreateEntity(organizationDto.getType());
            organization.setName(organizationDto.getName());
            organization.setType(organizationType);

            updateAssignment(organization, organizationDto);
            return organization;
        };
    }

    private void updateAssignment(Organization organization, OrganizationDto organizationDto) {
        // The WorkSeriesBundleAssignmentDto is now nested, so the updating must be handled here if present.
        Optional.ofNullable(organizationDto.getWorkSeriesBundleAssignment()).ifPresent(
                workSeriesBundleAssignmentDto -> {
                    Optional<Long> s = Optional.ofNullable(workSeriesBundleAssignmentDto.getWorkSchemaNodeId());
                    if (s.isPresent()) {
                        LongLongTuple bundleIdOrganizationIdTuple = new LongLongTuple(s.get(), organization.getId());
                        workSchemaNodeAssignmentService.postAssignments(List.of(bundleIdOrganizationIdTuple));
                    } else {
                        organization.getWorkSchemaNodeAssignment().setWorkSchemaNode(null);
                    }
                }
        );
    }

    public List<Organization> findRootOrganizations() {
        return organizationRepository.findRootOrganizations();
    }

}
