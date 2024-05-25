package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Primary.WorkSeriesSchemaBundleDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleAssignmentDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Dto.Generic.Utility.StringLongTuple;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesBundleAssignmentRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesSchemaBundleRepository;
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
public class WorkSeriesBundleAssignmentService extends AbstractBiIntersectionService<
        WorkSeriesBundleAssignment, WorkSeriesBundleAssignmentDto, Organization,
        Long,
        WorkSeriesSchemaBundle,
        UUID> {

    private final WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository;

    private final OrganizationRepository organizationRepository;

    private final WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository;

    public WorkSeriesBundleAssignmentService(WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository, OrganizationRepository organizationRepository, WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository) {
        this.workSeriesBundleAssignmentRepository = workSeriesBundleAssignmentRepository;
        this.organizationRepository = organizationRepository;
        this.workSeriesSchemaBundleRepository = workSeriesSchemaBundleRepository;
    }

    @Override
    protected PatchFromDto<WorkSeriesBundleAssignment, WorkSeriesBundleAssignmentDto> getPuttingFunction() {
        return ((workSeriesBundleAssignment, workSeriesBundleAssignmentDto) -> {
            WorkSeriesSchemaBundle currentAssignment = workSeriesBundleAssignment.getSeriesSchemaBundle();
            WorkSeriesSchemaBundle assignmentReferencedByDto;
            UUID assignmentDtoId = workSeriesBundleAssignmentDto.getWorkSeriesSchemaBundleId();
            if (assignmentDtoId != null) {
                if (currentAssignment == null || !currentAssignment.getId().equals(assignmentDtoId)) {
                    assignmentReferencedByDto = workSeriesSchemaBundleRepository.findById(assignmentDtoId).orElseThrow();
                    workSeriesBundleAssignment.setSeriesSchemaBundle(assignmentReferencedByDto);
                }
            } else {
                workSeriesBundleAssignment.setSeriesSchemaBundle(null);
            }
            return workSeriesBundleAssignment;
        });
    }

    @Override
    protected JpaRepository<WorkSeriesBundleAssignment, Long> getRepository() {
        return workSeriesBundleAssignmentRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkSeriesBundleAssignment> getSpecificationExecutor() {
        return workSeriesBundleAssignmentRepository;
    }

    @Override
    protected Specification<WorkSeriesBundleAssignment> createSpecFromDto(WorkSeriesBundleAssignmentDto workSeriesBundleAssignmentDto) {
        return super.createSpecFromDto(workSeriesBundleAssignmentDto);
    }


    @Override
    protected BiFunction<WorkSeriesSchemaBundle, Organization, WorkSeriesBundleAssignment> getIntersectionMapper() {
        return ((workSeriesSchemaBundle, organization) -> new WorkSeriesBundleAssignment(organization, workSeriesSchemaBundle));
    }

    @Override
    protected JpaRepository<Organization, Long> getRowEntityUJpaRepository() {
        return organizationRepository;
    }

    @Override
    protected JpaRepository<WorkSeriesSchemaBundle, UUID> getColumnEntityJpaRepository() {
        return workSeriesSchemaBundleRepository;
    }

    @Override
    protected Predicate<WorkSeriesBundleAssignmentDto> getSaveTransientEntityPredicate() {
        return workSeriesBundleAssignmentDto -> workSeriesBundleAssignmentDto.getWorkSeriesSchemaBundleId() != null;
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
    public List<WorkSeriesBundleAssignmentDto> postAssignments(List<StringLongTuple> assignmentList) {

        Set<Long> organizationIdSet = assignmentList.stream().map(StringLongTuple::aLong).collect(Collectors.toCollection(HashSet::new));
        List<Long> organizationIdList = new ArrayList<>(organizationIdSet);
        List<UUID> bundleIdList = assignmentList.stream().map(StringLongTuple::string).map(UUID::fromString).toList();

        Map<UUID, WorkSeriesSchemaBundle> bundleIdToBundleMap = workSeriesSchemaBundleRepository.findAllById(bundleIdList).stream().collect(Collectors.toMap(
                WorkSeriesSchemaBundle::getId,
                Function.identity()
        ));
        Map<Long, WorkSeriesBundleAssignment> organizationIdToAssignmentMap = workSeriesBundleAssignmentRepository.findByOrganization_IdIn(organizationIdList).stream().collect(Collectors.toMap(
                bundleAssignment -> bundleAssignment.getOrganization().getId(),
                Function.identity()
        ));
        List<WorkSeriesBundleAssignment> postedAssignments = new ArrayList<>();
        for (StringLongTuple bundleIdOrganizationIdTuple : assignmentList) {
            WorkSeriesSchemaBundle workSeriesSchemaBundle = bundleIdToBundleMap.get(UUID.fromString(bundleIdOrganizationIdTuple.string()));
            Optional.ofNullable(organizationIdToAssignmentMap.get(bundleIdOrganizationIdTuple.aLong()))
                    .ifPresent(assignment -> {
                        assignment.setSeriesSchemaBundle(workSeriesSchemaBundle);
                        organizationIdSet.remove(bundleIdOrganizationIdTuple.aLong());
                        postedAssignments.add(assignment);
                    });
        }
        List<Organization> allById = organizationRepository.findAllById(organizationIdList);
        Map<Long, Organization> partyMap = allById.stream().collect(Collectors.toMap(
                Organization::getId,
                Function.identity()
        ));
        for (StringLongTuple tuple : assignmentList) {
            Long l = tuple.aLong();
            if (!organizationIdSet.contains(l)) continue;
            Organization organization = partyMap.get(l);
            WorkSeriesSchemaBundle schemaBundle = bundleIdToBundleMap.get(UUID.fromString(tuple.string()));
            WorkSeriesBundleAssignment workSeriesBundleAssignment = new WorkSeriesBundleAssignment(organization, schemaBundle);
            postedAssignments.add(workSeriesBundleAssignment);
        }
        List<WorkSeriesBundleAssignment> bundleAssignments = workSeriesBundleAssignmentRepository.saveAllAndFlush(postedAssignments);
        return bundleAssignments.stream().map(WorkSeriesBundleAssignmentDto::extract).toList();

    }
}
