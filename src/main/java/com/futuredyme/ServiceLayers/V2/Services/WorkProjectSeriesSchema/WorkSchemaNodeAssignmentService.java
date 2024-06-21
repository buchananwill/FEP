package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Tertiary.WorkNodeAssignmentDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;

import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeAssignmentRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class WorkSchemaNodeAssignmentService extends AbstractBiIntersectionService<
        com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment, WorkNodeAssignmentDto, Organization,
        Long,
        WorkSchemaNode,
        Long> {


    private final WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository;

    private final OrganizationRepository organizationRepository;

    private final WorkSchemaNodeRepository workSchemaNodeRepository;

    public WorkSchemaNodeAssignmentService(WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository, OrganizationRepository organizationRepository, WorkSchemaNodeRepository workSchemaNodeRepository) {
        this.workSchemaNodeAssignmentRepository = workSchemaNodeAssignmentRepository;

        this.organizationRepository = organizationRepository;

        this.workSchemaNodeRepository = workSchemaNodeRepository;
    }

    @Override
    protected PatchFromDto<com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment, WorkNodeAssignmentDto> getPuttingFunction() {
        return ((workSeriesBundleAssignment, workSchemaNodeBundleAssignment) -> {
            WorkSchemaNode currentAssignment = workSeriesBundleAssignment.getWorkSchemaNode();
            WorkSchemaNode assignmentReferencedByDto;
            Long workSchemaNodeId = workSchemaNodeBundleAssignment.getWorkSchemaNodeId();
            if (workSchemaNodeId != null) {
                if (currentAssignment == null || !currentAssignment.getId().equals(workSchemaNodeId)) {
                    assignmentReferencedByDto = workSchemaNodeRepository.findById(workSchemaNodeId).orElseThrow();
                    workSeriesBundleAssignment.setWorkSchemaNode(assignmentReferencedByDto);
                }
            } else {
                workSeriesBundleAssignment.setWorkSchemaNode(null);
            }
            return workSeriesBundleAssignment;
        });
    }

    @Override
    protected JpaRepository<com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment, Long> getRepository() {
        return workSchemaNodeAssignmentRepository;
    }

    @Override
    protected JpaSpecificationExecutor<com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment> getSpecificationExecutor() {
        return workSchemaNodeAssignmentRepository;
    }

    @Override
    protected Specification<com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment> createSpecFromDto(WorkNodeAssignmentDto workSeriesBundleAssignmentDto) {
        return super.createSpecFromDto(workSeriesBundleAssignmentDto);
    }


    @Override
    protected BiFunction<WorkSchemaNode, Organization, com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment> getIntersectionMapper() {
        return ((workSeriesSchemaBundle, organization) -> new com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment(organization, workSeriesSchemaBundle));
    }

    @Override
    protected JpaRepository<Organization, Long> getRowEntityUJpaRepository() {
        return organizationRepository;
    }

    @Override
    protected JpaRepository<WorkSchemaNode, Long> getColumnEntityJpaRepository() {
        return workSchemaNodeRepository;
    }

    @Override
    protected Predicate<WorkNodeAssignmentDto> getSaveTransientEntityPredicate() {
        return workSeriesBundleAssignmentDto -> workSeriesBundleAssignmentDto.getWorkSchemaNodeId() != null;
    }

    @Override
    protected String getEntityBFieldName() {
        return WorkSeriesSchemaBundle.CAMEL_CASE;
    }

    @Override
    protected String getEntityAFieldName() {
        return Organization.CAMEL_CASE;
    }

    /**
     * This is a generalizable logic pattern. Write a type-generic method taking functional parameters if necessary.
     * */
    @Transactional
    public List<WorkNodeAssignmentDto> postAssignments(List<LongLongTuple> assignmentList) {

        Set<Long> organizationIdSet = assignmentList.stream().map(LongLongTuple::longOne).collect(Collectors.toCollection(HashSet::new));
        List<Long> organizationIdList = new ArrayList<>(organizationIdSet);
        List<Long> workSchemaNodeIdList = assignmentList.stream().map(LongLongTuple::longTwo).toList();

        Map<Long, WorkSchemaNode> nodeIdToNodeMap = MappingFunctions.mapIdsToEntities(workSchemaNodeRepository.findAllById(workSchemaNodeIdList));
        Map<Long, com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment> organizationIdToAssignmentMap = workSchemaNodeAssignmentRepository.findByOrganization_IdIn(organizationIdList).stream().collect(Collectors.toMap(
                bundleAssignment -> bundleAssignment.getOrganization().getId(),
                Function.identity()
        ));
        List<com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment> postedAssignments = new ArrayList<>();
        for (LongLongTuple bundleIdOrganizationIdTuple : assignmentList) {
            WorkSchemaNode workSeriesSchemaBundle = nodeIdToNodeMap.get(bundleIdOrganizationIdTuple.longTwo());
            Optional.ofNullable(organizationIdToAssignmentMap.get(bundleIdOrganizationIdTuple.longOne()))
                    .ifPresent(assignment -> {
                        assignment.setWorkSchemaNode(workSeriesSchemaBundle);
                        organizationIdSet.remove(bundleIdOrganizationIdTuple.longOne());
                        postedAssignments.add(assignment);
                    });
        }
        List<Organization> allById = organizationRepository.findAllById(organizationIdList);
        Map<Long, Organization> partyMap = allById.stream().collect(Collectors.toMap(
                Organization::getId,
                Function.identity()
        ));
        for (LongLongTuple tuple : assignmentList) {
            Long l = tuple.longOne();
            if (!organizationIdSet.contains(l)) continue;
            Organization organization = partyMap.get(l);
            WorkSchemaNode schemaBundle = nodeIdToNodeMap.get(tuple.longTwo());
            com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment workSchemaNodeAssignment = new com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment(organization, schemaBundle);
            postedAssignments.add(workSchemaNodeAssignment);
        }
        List<com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment> bundleAssignments = workSchemaNodeAssignmentRepository.saveAllAndFlush(postedAssignments);
        return bundleAssignments.stream().map(WorkNodeAssignmentDto::extract).toList();

    }
}
