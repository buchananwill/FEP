package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.DeliveryAllocation;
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
        Map<Integer, String> periodVenueAssignments,
        List<Integer> enrolledStudentIds,
        List<Integer> assignedTeacherIds,
        Integer requiredNumberOfPeriods,
        String name,
        String subject,
        String id) {

    public static LessonCycleDTO extractLessonCycleDTOWithMaps(ServiceProductCycle serviceProductCycle, Map<ServiceProductCycle, List<ServiceProductDelivery>> serviceProductCycleListMap, Map<ServiceProductCycle, UUID> serviceProductCycleToSchemaUUIDMap, Map<UUID, List<DeliveryAllocation>> deliveryAllocationsByServiceProductCycleSchemaIds) {
        UUID schemaUUID = serviceProductCycleToSchemaUUIDMap.get(serviceProductCycle);
        List<DeliveryAllocation> deliveryAllocations = deliveryAllocationsByServiceProductCycleSchemaIds.get(schemaUUID);
        List<ServiceProductDelivery> serviceProductDeliveries = serviceProductCycleListMap.get(serviceProductCycle);
        Map<Integer, String> periodIdToVenuAssignmentUuidMap = serviceProductDeliveries.stream().map(ServiceProductDelivery::getCycleSubspan).map(CycleSubspan::getId)
                .collect(Collectors.toMap(
                        key -> key,
                        key -> ""
                ));
        Integer requiredNumberOfPeriods = deliveryAllocations.stream().map(deliveryAllocation -> (deliveryAllocation.getSize() * deliveryAllocation.getCount())).reduce(Integer::sum).orElse(0);

        String cycleName = ElectiveDTO.getSubjectDescription(serviceProductCycle.getServiceProductCycleSchema().getServiceProductType()) +
                ", Year " +
                serviceProductCycle.getServiceProductCycleSchema().getKnowledgeLevel().getLevelOrdinal();
        UUID id = serviceProductCycle.getId();
        @NotNull String knowledgeDomain = serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain().getName();
        List<Integer> list = serviceProductDeliveries.stream().map(ServiceProductDelivery::getProviderPartyRole).map(ProviderPartyRole::getId).toList();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), list, requiredNumberOfPeriods, cycleName, knowledgeDomain, id.toString() );
    }
}
