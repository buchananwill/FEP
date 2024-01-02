package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Schema.DeliveryAllocation;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductDelivery;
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

    public static LessonCycleDTO extractLessonCycleDTOWithMaps(ServiceProductSeries serviceProductSeries, Map<ServiceProductSeries, List<ServiceProductDelivery>> serviceProductCycleListMap, Map<ServiceProductSeries, UUID> serviceProductCycleToSchemaUUIDMap, Map<UUID, List<DeliveryAllocation>> deliveryAllocationsByServiceProductCycleSchemaIds) {
        UUID schemaUUID = serviceProductCycleToSchemaUUIDMap.get(serviceProductSeries);
        List<DeliveryAllocation> deliveryAllocations = deliveryAllocationsByServiceProductCycleSchemaIds.get(schemaUUID);
        List<ServiceProductDelivery> serviceProductDeliveries = serviceProductCycleListMap.get(serviceProductSeries);
        Map<Integer, String> periodIdToVenuAssignmentUuidMap = serviceProductDeliveries.stream().map(ServiceProductDelivery::getCycleSubspan).map(CycleSubspan::getId)
                .collect(Collectors.toMap(
                        key -> key,
                        key -> ""
                ));
        Integer requiredNumberOfPeriods = deliveryAllocations.stream().map(deliveryAllocation -> (deliveryAllocation.getSize() * deliveryAllocation.getCount())).reduce(Integer::sum).orElse(0);

        String cycleName = ElectiveDTO.getSubjectDescription(serviceProductSeries.getServiceProductCycleSchema().getServiceProductType()) +
                ", Year " +
                serviceProductSeries.getServiceProductCycleSchema().getKnowledgeLevel().getLevelOrdinal();
        UUID id = serviceProductSeries.getId();
        @NotNull String knowledgeDomain = serviceProductSeries.getServiceProductCycleSchema().getKnowledgeDomain().getName();
        List<Integer> list = serviceProductDeliveries.stream().map(ServiceProductDelivery::getProviderPartyRole).map(ProviderPartyRole::getId).toList();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), list, requiredNumberOfPeriods, cycleName, knowledgeDomain, id.toString() );
    }
}
