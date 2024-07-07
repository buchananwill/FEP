package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeAssignmentDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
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
        WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto, Organization,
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
    protected PatchFromDto<WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto> getPatchingFunction() {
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
    protected JpaRepository<WorkSchemaNodeAssignment, Long> getRepository() {
        return workSchemaNodeAssignmentRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkSchemaNodeAssignment> getSpecificationExecutor() {
        return workSchemaNodeAssignmentRepository;
    }

    @Override
    protected Specification<WorkSchemaNodeAssignment> createSpecFromDto(WorkSchemaNodeAssignmentDto workSeriesBundleAssignmentDto) {
        return super.createSpecFromDto(workSeriesBundleAssignmentDto);
    }


    @Override
    protected BiFunction<WorkSchemaNode, Organization, WorkSchemaNodeAssignment> getIntersectionMapper() {
        return ((workSeriesSchemaBundle, organization) -> new WorkSchemaNodeAssignment(organization, workSeriesSchemaBundle));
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
    protected Predicate<WorkSchemaNodeAssignmentDto> getSaveTransientEntityPredicate() {
        return workSeriesBundleAssignmentDto -> workSeriesBundleAssignmentDto.getWorkSchemaNodeId() != null;
    }

    @Override
    protected String getEntityBFieldName() {
        return "workSchemaNode";
    }

    @Override
    protected String getEntityAFieldName() {
        return Organization.CAMEL_CASE;
    }

    /**
     * This is a generalizable logic pattern. Write a type-generic method taking functional parameters if necessary.
     * */
    @Transactional
    public List<WorkSchemaNodeAssignmentDto> postAssignments(List<LongLongTuple> assignmentList) {

        Set<Long> organizationIdSet = assignmentList.stream().map(LongLongTuple::longTwo).collect(Collectors.toCollection(HashSet::new));
        List<Long> organizationIdList = new ArrayList<>(organizationIdSet);
        List<Long> workSchemaNodeIdList = assignmentList.stream().map(LongLongTuple::longOne).toList();

        Map<Long, WorkSchemaNode> nodeIdToNodeMap = MappingFunctions.mapIdsToEntities(workSchemaNodeRepository.findAllById(workSchemaNodeIdList));
        Map<Long, WorkSchemaNodeAssignment> organizationIdToAssignmentMap = workSchemaNodeAssignmentRepository.findByOrganization_IdIn(organizationIdList).stream().collect(Collectors.toMap(
                bundleAssignment -> bundleAssignment.getOrganization().getId(),
                Function.identity()
        ));
        List<WorkSchemaNodeAssignment> postedAssignments = new ArrayList<>();
        for (LongLongTuple workSchemaNodeIdOrganizationIdTuple : assignmentList) {
            Long workSchemaNodeId = workSchemaNodeIdOrganizationIdTuple.longOne();
            Long organizationId = workSchemaNodeIdOrganizationIdTuple.longTwo();
            WorkSchemaNode workSeriesSchemaBundle = nodeIdToNodeMap.get(workSchemaNodeId);
            Optional.ofNullable(organizationIdToAssignmentMap.get(organizationId))
                    .ifPresent(assignment -> {
                        assignment.setWorkSchemaNode(workSeriesSchemaBundle);
                        organizationIdSet.remove(organizationId);
                        postedAssignments.add(assignment);
                    });
        }
        List<Organization> allById = organizationRepository.findAllById(organizationIdList);
        Map<Long, Organization> partyMap = allById.stream().collect(Collectors.toMap(
                Organization::getId,
                Function.identity()
        ));
        for (LongLongTuple tuple : assignmentList) {
            Long workSchemaNodeId = tuple.longOne();
            Long organizationId = tuple.longTwo();
            if (!organizationIdSet.contains(organizationId)) continue;
            Organization organization = partyMap.get(organizationId);
            WorkSchemaNode schemaBundle = nodeIdToNodeMap.get(workSchemaNodeId);
            WorkSchemaNodeAssignment workSchemaNodeAssignment = new WorkSchemaNodeAssignment(organization, schemaBundle);
            postedAssignments.add(workSchemaNodeAssignment);
        }
        List<WorkSchemaNodeAssignment> bundleAssignments = workSchemaNodeAssignmentRepository.saveAllAndFlush(postedAssignments);
        return bundleAssignments.stream().map(WorkSchemaNodeAssignmentDto::extract).toList();

    }


}
