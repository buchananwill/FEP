package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Secondary.WorkSeriesBundleAssignmentDto;
import com.futuredyme.Dto.Generic.Secondary.WorkSeriesSchemaBundleLeanDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesBundleAssignmentRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesSchemaBundleRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractIntersectionService;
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
public class WorkSeriesBundleAssignmentService extends AbstractIntersectionService<
        Organization,
        Long,
        WorkSeriesBundleAssignment,
        WorkSeriesBundleAssignmentDto,
        WorkSeriesSchemaBundle,
        Long> {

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
            WorkSeriesSchemaBundle dtoAssignment;
            WorkSeriesSchemaBundleLeanDto workSeriesSchemaBundleLeanDto = workSeriesBundleAssignmentDto.getWorkSeriesSchemaBundle();
            if (workSeriesSchemaBundleLeanDto != null) {
                Long assignmentDtoId = workSeriesBundleAssignmentDto.getId();
                if (currentAssignment == null || !currentAssignment.getId().equals(assignmentDtoId)) {
                    dtoAssignment = workSeriesSchemaBundleRepository.findById(workSeriesSchemaBundleLeanDto.getId()).orElseThrow();
                    workSeriesBundleAssignment.setSeriesSchemaBundle(dtoAssignment);
                }
            } else {
                workSeriesBundleAssignment.setSeriesSchemaBundle(null);
            }
            return workSeriesBundleAssignment;
        });
    }

    @Transactional
    public List<WorkSeriesBundleAssignmentDto> getAssignmentsByOrgTypeId(Long typeName) {
        List<Organization> byOrganizationTypeName = organizationRepository.findByType_Id(typeName);
        List<Long> list = byOrganizationTypeName.stream().map(Organization::getId).toList();
        List<WorkSeriesBundleAssignment> bundleDeliveries = workSeriesBundleAssignmentRepository.findByOrganization_IdIn(list);
        return bundleDeliveries.stream().map(WorkSeriesBundleAssignmentDto::extract).toList();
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
    protected BiFunction<WorkSeriesSchemaBundle, Organization, WorkSeriesBundleAssignment> getIntersectionMapper() {
        return ((workSeriesSchemaBundle, organization) -> new WorkSeriesBundleAssignment(organization, workSeriesSchemaBundle));
    }

    @Override
    protected JpaRepository<Organization, Long> getRowEntityUJpaRepository() {
        return organizationRepository;
    }

    @Override
    protected JpaRepository<WorkSeriesSchemaBundle, Long> getColumnEntityJpaRepository() {
        return workSeriesSchemaBundleRepository;
    }

    @Override
    protected Predicate<WorkSeriesBundleAssignmentDto> getSaveTransientEntityPredicate() {
        return workSeriesBundleAssignmentDto -> workSeriesBundleAssignmentDto.getWorkSeriesSchemaBundle() != null;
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
    public List<WorkSeriesBundleAssignmentDto> postAssignments(List<LongLongTuple> deliveryList) {

        Set<Long> organizationIdSet = deliveryList.stream().map(LongLongTuple::longOne).collect(Collectors.toCollection(HashSet::new));
        List<Long> organizationIdList = new ArrayList<>(organizationIdSet);
        List<Long> bundleIdList = deliveryList.stream().map(LongLongTuple::longTwo).toList();

        Map<Long, WorkSeriesSchemaBundle> bundleIdToBundleMap = workSeriesSchemaBundleRepository.findAllById(bundleIdList).stream().collect(Collectors.toMap(
                WorkSeriesSchemaBundle::getId,
                Function.identity()
        ));
        Map<Long, WorkSeriesBundleAssignment> partyIdToDeliveryMap = workSeriesBundleAssignmentRepository.findByOrganization_IdIn(organizationIdList).stream().collect(Collectors.toMap(
                delivery -> delivery.getOrganization().getId(),
                Function.identity()
        ));
        List<WorkSeriesBundleAssignment> postedDeliveries = new ArrayList<>();
        for (LongLongTuple longLongTuple : deliveryList) {
            WorkSeriesSchemaBundle workSeriesSchemaBundle = bundleIdToBundleMap.get(longLongTuple.longTwo());
            Optional.ofNullable(partyIdToDeliveryMap.get(longLongTuple.longOne()))
                    .ifPresent(delivery -> {
                        delivery.setSeriesSchemaBundle(workSeriesSchemaBundle);
                        organizationIdSet.remove(longLongTuple.longOne());
                        postedDeliveries.add(delivery);
                    });
        }
        List<Organization> allById = organizationRepository.findAllById(organizationIdList);
        Map<Long, Organization> partyMap = allById.stream().collect(Collectors.toMap(
                Organization::getId,
                Function.identity()
        ));
        for (LongLongTuple tuple : deliveryList) {
            Long l = tuple.longOne();
            if (!organizationIdSet.contains(l)) continue;
            Organization organization = partyMap.get(l);
            WorkSeriesSchemaBundle schemaBundle = bundleIdToBundleMap.get(tuple.longTwo());
            WorkSeriesBundleAssignment workSeriesBundleAssignment = new WorkSeriesBundleAssignment(organization, schemaBundle);
            postedDeliveries.add(workSeriesBundleAssignment);
        }
        List<WorkSeriesBundleAssignment> bundleDeliveries = workSeriesBundleAssignmentRepository.saveAllAndFlush(postedDeliveries);
        return bundleDeliveries.stream().map(WorkSeriesBundleAssignmentDto::extract).toList();

    }
}
