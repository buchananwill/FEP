package com.futuredyme.ServiceLayers.V2.Services.Party.Organization;

import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Dto.OrganizationWorkHierarchyDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository;
import com.futuredyme.Sandbox.RecordInputSource;
import com.futuredyme.Sandbox.SchoolGenerators.UpwardsRecursingHierarchyCreator;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeAssignmentRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkSchema.WorkSchemaNode.WorkSchemaNodeAssignmentService;
import com.futuredyme.ServiceLayers.V2.Services.WorkSchema.WorkSchemaNode.WorkSchemaNodeGraphService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrganizationService extends AbstractBaseWithTypeService<
        Organization, OrganizationDto, OrganizationType, OrganizationTypeDto
        > {

    private final OrganizationRepository organizationRepository;


    private final WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService;

    private final WorkSchemaNodeGraphService workSchemaNodeGraphService;

    private final OrganizationTypeService organizationTypeService;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository workSchemaNodeRootTotalDeliveryAllocationRollupRepository;
    private final WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository;

    public OrganizationService(OrganizationRepository organizationRepository, WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService, WorkSchemaNodeGraphService workSchemaNodeGraphService, OrganizationTypeService organizationTypeService,
                               WorkSchemaNodeRepository workSchemaNodeRepository, WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository workSchemaNodeRootTotalDeliveryAllocationRollupRepository,
                               WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository) {
        this.organizationRepository = organizationRepository;

        this.workSchemaNodeAssignmentService = workSchemaNodeAssignmentService;
        this.workSchemaNodeGraphService = workSchemaNodeGraphService;
        this.organizationTypeService = organizationTypeService;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.workSchemaNodeRootTotalDeliveryAllocationRollupRepository = workSchemaNodeRootTotalDeliveryAllocationRollupRepository;
        this.workSchemaNodeAssignmentRepository = workSchemaNodeAssignmentRepository;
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
    protected Specification<Organization> createSpecFromDto(OrganizationDto organizationDto) {
        Specification<Organization> specificationType = SpecificationUtils.createSpecificationWithOptional(root -> root.get("type").get("name"), Optional.of(organizationDto).map(OrganizationDto::getType).map(OrganizationTypeDto::getName));
        Specification<Organization> specificationName = SpecificationUtils.createSpecificationWithOptional(root -> root.get("name"), Optional.of(organizationDto).map(OrganizationDto::getName));

        return specificationType.and(specificationName);
    }

    @Override
    protected BiFunction<OrganizationType, OrganizationDto, Organization> getCreateEntityWithTypeAndDtoFunction() {
        return (type, dto) -> {
            Organization organization = new Organization(dto.getName(), type);
            // If present, the assignment entity must be instantiated even if the assignment itself is null.
            Optional.ofNullable(dto.getWorkSchemaNodeAssignment())
                    .ifPresent(assignmentDto -> {
                        Boolean falseWhenAssignmentIsPresentButInvalid = Optional.ofNullable(assignmentDto.getWorkSchemaNodeId())
                                .map(workSchemaNodeRootTotalDeliveryAllocationRollupRepository::existsById)
                                .orElse(true);
                        if (falseWhenAssignmentIsPresentButInvalid) {
                            new WorkSchemaNodeAssignment(organization, assignmentDto.getWorkSchemaNodeId());
                        }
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
        Optional.ofNullable(organizationDto.getWorkSchemaNodeAssignment()).ifPresent(
                workSeriesBundleAssignmentDto -> {
                    Optional<Long> s = Optional.ofNullable(workSeriesBundleAssignmentDto.getWorkSchemaNodeId());
                    if (s.isPresent()) {
                        LongLongTuple bundleIdOrganizationIdTuple = new LongLongTuple(s.get(), organization.getId());
                        workSchemaNodeAssignmentService.postAssignments(List.of(bundleIdOrganizationIdTuple));
                    } else {
                        organization.getWorkSchemaNodeAssignment().setWorkSchemaNodeId(null);
                    }
                }
        );
    }

    public List<Organization> findRootOrganizations() {
        return organizationRepository.findRootOrganizations();
    }

    @Transactional
    public void postOrganizationWorkHierarchy(List<OrganizationWorkHierarchyDto> organizationWorkHierarchyDtos) {
        Set<String> typeNameSet = organizationWorkHierarchyDtos.stream().map(OrganizationWorkHierarchyDto::typeName)
                .collect(Collectors.toSet());
        List<OrganizationType> organizationTypes = organizationTypeService.findByNameIn(typeNameSet);
        Map<String, OrganizationType> nameToTypeMap = MappingFunctions.getNameToEntityMap(organizationTypes);
        Map<OrganizationWorkHierarchyDto, Set<OrganizationWorkHierarchyDto>> childToParentSetsMap = MappingFunctions.getChildToParentSetsMap(organizationWorkHierarchyDtos);
        Map<OrganizationWorkHierarchyDto, Organization> hierarchy = getDtoOrganizationMap(organizationWorkHierarchyDtos, nameToTypeMap, childToParentSetsMap);
        assignWorkSchemaNodes(hierarchy);
    }

    private void assignWorkSchemaNodes(Map<OrganizationWorkHierarchyDto, Organization> hierarchy) {
        Set<String> workSchemaNodeNameSet = hierarchy.keySet().stream().map(OrganizationWorkHierarchyDto::workSchemaNodeName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<WorkSchemaNode> workSchemaNodesForAssigning = workSchemaNodeRepository.findByNameIn(workSchemaNodeNameSet);
        Map<String, WorkSchemaNode> nameToWorkSchemaNodeMap = MappingFunctions.getNameToEntityMap(workSchemaNodesForAssigning);
        List<WorkSchemaNodeAssignment> assignmentsList = hierarchy.entrySet().stream().map((entry) -> Optional.ofNullable(entry.getKey().workSchemaNodeName())
                .map(nameToWorkSchemaNodeMap::get)
                .map(wsn -> new WorkSchemaNodeAssignment(entry.getValue(), wsn.getId()))
                .orElse(null)).filter(Objects::nonNull).toList();
        workSchemaNodeAssignmentRepository.saveAllAndFlush(assignmentsList);
    }

    private Map<OrganizationWorkHierarchyDto, Organization> getDtoOrganizationMap(List<OrganizationWorkHierarchyDto> organizationWorkHierarchyDtos, Map<String, OrganizationType> nameToEntityMap, Map<OrganizationWorkHierarchyDto, Set<OrganizationWorkHierarchyDto>> childToParentSetsMap) {
        Function<OrganizationWorkHierarchyDto, Organization> organizationFunction = dto -> new Organization(dto.name(), nameToEntityMap.get(dto.typeName()));
        UpwardsRecursingHierarchyCreator<OrganizationWorkHierarchyDto, Organization> hierarchyCreator = new UpwardsRecursingHierarchyCreator<>(organizationFunction, organizationRepository::saveAllAndFlush);
        return hierarchyCreator.createHierarchy(new RecordInputSource<>(new HashSet<>(organizationWorkHierarchyDtos), childToParentSetsMap));
    }

    public void makeAssignedWorkSchemaNodeUnique(Long organizationId) {
        Optional.ofNullable(getEntityById(organizationId))
                .map(Organization::getWorkSchemaNodeAssignment)
                .ifPresent(assignment -> {
                    Optional.ofNullable(assignment.getWorkSchemaNodeId())
                            .map(workSchemaNodeGraphService::cloneSubTree)
                            .ifPresent(assignment::setWorkSchemaNodeId);


                });
    }
}
