package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.SpanAllocation;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProduct;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductDelivery;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public record LessonCycleDTO(
        Map<Long, String> periodVenueAssignments,
        List<Integer> enrolledStudentIds,
        List<Integer> assignedTeacherIds,
        Integer requiredNumberOfPeriods,
        String name,
        String subject,
        String id) {
    public static LessonCycleDTO extractLessonCycleDTO(ServiceProductCycle serviceProductCycle) {
        Map<Long, String> periodIdToVenuAssignmentUuidMap = serviceProductCycle.getAllCycleSubspans().stream().map(CycleSubspan::getId).collect(Collectors.toMap(
                key -> key,
                key -> ""
        ));
        int requiredNumberOfPeriods = serviceProductCycle.getServiceProductCycleSchema().getSpanAllocationsPerCycle();
        String cycleName = serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain().getName() +
                ", Year " +
                serviceProductCycle.getServiceProductCycleSchema().getKnowledgeLevel().getLevelOrdinal();
        UUID id = serviceProductCycle.getId();
        KnowledgeDomain knowledgeDomain = serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain();
        List<Integer> list = serviceProductCycle.getServiceProducts().stream().map(ServiceProduct::getProviderPartyRole).map(ProviderPartyRole::getId).toList();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), list, requiredNumberOfPeriods, cycleName, knowledgeDomain.getName(), id.toString() );
    }

    public static LessonCycleDTO extractLessonCycleDTOWithMaps(ServiceProductCycle serviceProductCycle, Map<ServiceProductCycle, List<ServiceProductDelivery>> serviceProductCycleListMap, Map<ServiceProductCycle, UUID> serviceProductCycleToSchemaUUIDMap, Map<UUID, List<SpanAllocation>> spanAllocationsByServiceProductCycleSchemaIds) {
        UUID schemaUUID = serviceProductCycleToSchemaUUIDMap.get(serviceProductCycle);
        List<SpanAllocation> spanAllocations = spanAllocationsByServiceProductCycleSchemaIds.get(schemaUUID);
        List<ServiceProductDelivery> serviceProductDeliveries = serviceProductCycleListMap.get(serviceProductCycle);
        Map<Long, String> periodIdToVenuAssignmentUuidMap = serviceProductDeliveries.stream().map(ServiceProductDelivery::getCycleSubspan).map(CycleSubspan::getId)
                .collect(Collectors.toMap(
                        key -> key,
                        key -> ""
                ));
        Integer requiredNumberOfPeriods = spanAllocations.stream().map(spanAllocation -> (spanAllocation.getSize() * spanAllocation.getCount())).reduce(Integer::sum).orElse(0);

        String cycleName = ElectiveDTO.getSubjectDescription(serviceProductCycle.getServiceProductCycleSchema().getServiceProductType()) +
                ", Year " +
                serviceProductCycle.getServiceProductCycleSchema().getKnowledgeLevel().getLevelOrdinal();
        UUID id = serviceProductCycle.getId();
        @NotNull String knowledgeDomain = serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain().getName();
        List<Integer> list = serviceProductDeliveries.stream().map(ServiceProductDelivery::getProviderPartyRole).map(ProviderPartyRole::getId).toList();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), list, requiredNumberOfPeriods, cycleName, knowledgeDomain, id.toString() );
    }
}
