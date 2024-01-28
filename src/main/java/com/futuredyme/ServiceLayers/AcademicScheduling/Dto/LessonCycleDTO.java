package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Generic.Data.Roles.Role;
import com.futuredyme.Generic.Timetables.Models.CycleSubspan;
import com.futuredyme.Generic.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.Generic.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.Generic.ServiceScheduling.ServiceProductDelivery;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public record LessonCycleDTO(
        Map<Long, String> periodVenueAssignments,
        List<Integer> enrolledStudentIds,
        List<Long> assignedTeacherIds,
        Integer requiredNumberOfPeriods,
        String name,
        String subject,
        String id) {

    public static LessonCycleDTO extractLessonCycleDTOWithMaps(ServiceProductSeries serviceProductSeries, Map<ServiceProductSeries, List<ServiceProductDelivery>> serviceProductSeriesListMap, Map<ServiceProductSeries, UUID> serviceProductSeriesToSchemaUUIDMap, Map<UUID, List<DeliveryAllocation>> deliveryAllocationsByServiceProductCycleSchemaIds) {
        UUID schemaUUID = serviceProductSeriesToSchemaUUIDMap.get(serviceProductSeries);
        List<DeliveryAllocation> deliveryAllocations = deliveryAllocationsByServiceProductCycleSchemaIds.get(schemaUUID);
        List<ServiceProductDelivery> serviceProductDeliveries = serviceProductSeriesListMap.get(serviceProductSeries);
        Map<Long, String> periodIdToVenuAssignmentUuidMap = serviceProductDeliveries.stream().map(ServiceProductDelivery::getCycleSubspan).map(CycleSubspan::getId)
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
        List<Long> list = serviceProductDeliveries.stream().map(ServiceProductDelivery::getProviderPartyRole).map(Role::getId).toList();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), list, requiredNumberOfPeriods, cycleName, knowledgeDomain, id.toString() );
    }
}
