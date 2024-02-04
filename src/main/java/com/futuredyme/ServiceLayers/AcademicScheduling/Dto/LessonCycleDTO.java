package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Generic.Data.Roles.ProviderRole;
import com.futuredyme.Generic.Data.Models.CycleSubspan;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.Generic.Data.ServiceScheduling.WorkProjectSeries;
import com.futuredyme.Generic.Data.ServiceScheduling.WorkTaskSeriesUnit;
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

    public static LessonCycleDTO extractLessonCycleDTOWithMaps(WorkProjectSeries workProjectSeries, Map<WorkProjectSeries, List<WorkTaskSeriesUnit>> serviceProductSeriesListMap, Map<WorkProjectSeries, UUID> serviceProductSeriesToSchemaUUIDMap, Map<UUID, List<DeliveryAllocation>> deliveryAllocationsByServiceProductCycleSchemaIds) {
        UUID schemaUUID = serviceProductSeriesToSchemaUUIDMap.get(workProjectSeries);
        List<DeliveryAllocation> deliveryAllocations = deliveryAllocationsByServiceProductCycleSchemaIds.get(schemaUUID);
        List<WorkTaskSeriesUnit> serviceProductDeliveries = serviceProductSeriesListMap.get(workProjectSeries);
        Map<Integer, String> periodIdToVenuAssignmentUuidMap = serviceProductDeliveries.stream().map(WorkTaskSeriesUnit::getCycleSubspan).map(CycleSubspan::getId)
                .collect(Collectors.toMap(
                        key -> key,
                        key -> ""
                ));
        Integer requiredNumberOfPeriods = deliveryAllocations.stream().map(deliveryAllocation -> (deliveryAllocation.getSize() * deliveryAllocation.getCount())).reduce(Integer::sum).orElse(0);

        String cycleName = ElectiveDTO.getSubjectDescription(workProjectSeries.getServiceProductCycleSchema().getServiceProductType()) +
                ", Year " +
                workProjectSeries.getServiceProductCycleSchema().getKnowledgeLevel().getLevelOrdinal();
        UUID id = workProjectSeries.getId();
        @NotNull String knowledgeDomain = workProjectSeries.getServiceProductCycleSchema().getKnowledgeDomain().getName();
        List<Integer> list = serviceProductDeliveries.stream().map(WorkTaskSeriesUnit::getProviderPartyRole).map(ProviderRole::getId).toList();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), list, requiredNumberOfPeriods, cycleName, knowledgeDomain, id.toString() );
    }
}
