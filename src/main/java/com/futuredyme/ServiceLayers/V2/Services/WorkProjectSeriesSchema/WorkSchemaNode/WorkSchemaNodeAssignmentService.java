package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeAssignmentDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeAssignmentRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkSchemaNodeAssignmentService extends AbstractBaseService<
        WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto, Long
        > {


    private final WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository;

    private final OrganizationRepository organizationRepository;

    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository workSchemaNodeRootTotalDeliveryAllocationRollupRepository;

    public WorkSchemaNodeAssignmentService(WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository, OrganizationRepository organizationRepository, WorkSchemaNodeRepository workSchemaNodeRepository, WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository workSchemaNodeRootTotalDeliveryAllocationRollupRepository) {
        this.workSchemaNodeAssignmentRepository = workSchemaNodeAssignmentRepository;

        this.organizationRepository = organizationRepository;

        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.workSchemaNodeRootTotalDeliveryAllocationRollupRepository = workSchemaNodeRootTotalDeliveryAllocationRollupRepository;
    }

    @Override
    protected Function<WorkSchemaNodeAssignmentDto, WorkSchemaNodeAssignment> getEntityCreationFunction() {
        return workSchemaNodeAssignmentDto -> organizationRepository.findById(workSchemaNodeAssignmentDto.getId())
                .map(org -> new WorkSchemaNodeAssignment(org, workSchemaNodeAssignmentDto.getWorkSchemaNodeId()))
                .orElseThrow();
    }

    @Override
    protected PatchFromDto<WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto> getPatchingFunction() {
        return ((workSeriesBundleAssignment, workSchemaNodeBundleAssignment) -> {
            Long currentAssignment = workSeriesBundleAssignment.getWorkSchemaNodeId();
            WorkSchemaNode assignmentReferencedByDto;
            Long workSchemaNodeId = workSchemaNodeBundleAssignment.getWorkSchemaNodeId();
            if (workSchemaNodeId != null) {
                if (currentAssignment == null || !currentAssignment.equals(workSchemaNodeId)) {
                    boolean assignmentIsValid = workSchemaNodeRootTotalDeliveryAllocationRollupRepository.existsById(workSchemaNodeId);
                    if (assignmentIsValid) workSeriesBundleAssignment.setWorkSchemaNodeId(workSchemaNodeId);
                }
            } else {
                workSeriesBundleAssignment.setWorkSchemaNodeId(null);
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
            WorkSchemaNode workSchemaNode = nodeIdToNodeMap.get(workSchemaNodeId);
            Optional.ofNullable(organizationIdToAssignmentMap.get(organizationId))
                    .ifPresent(assignment -> {
                        assignment.setWorkSchemaNodeId(workSchemaNode.getId());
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
            WorkSchemaNode workSchemaNode = nodeIdToNodeMap.get(workSchemaNodeId);
            WorkSchemaNodeAssignment workSchemaNodeAssignment = new WorkSchemaNodeAssignment(organization, workSchemaNode.getId());
            postedAssignments.add(workSchemaNodeAssignment);
        }
        List<WorkSchemaNodeAssignment> bundleAssignments = workSchemaNodeAssignmentRepository.saveAllAndFlush(postedAssignments);
        return bundleAssignments.stream().map(WorkSchemaNodeAssignmentDto::extract).toList();

    }


}
