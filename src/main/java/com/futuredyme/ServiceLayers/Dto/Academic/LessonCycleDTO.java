package com.futuredyme.ServiceLayers.Dto.Academic;

import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnit;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public record LessonCycleDTO(
        Map<Long, String> periodVenueAssignments,
        List<Long> enrolledStudentIds,
        List<Long> assignedTeacherIds,
        Integer requiredNumberOfPeriods,
        String name,
        String subject,
        String id) {

    public static LessonCycleDTO extractLessonCycleDTOWithMaps(WorkProjectSeries workProjectSeries, Map<WorkProjectSeries, List<WorkTaskSeriesUnit>> serviceProductSeriesListMap, Map<WorkProjectSeries, UUID> serviceProductSeriesToSchemaUUIDMap, Map<UUID, List<DeliveryAllocation>> deliveryAllocationsByServiceProductCycleSchemaIds) {
        UUID schemaUUID = serviceProductSeriesToSchemaUUIDMap.get(workProjectSeries);
        List<DeliveryAllocation> deliveryAllocations = deliveryAllocationsByServiceProductCycleSchemaIds.get(schemaUUID);
        List<WorkTaskSeriesUnit> workTaskSeriesUnits = serviceProductSeriesListMap.get(workProjectSeries);
        Map<Long, String> periodIdToVenuAssignmentUuidMap = workTaskSeriesUnits.stream().map(WorkTaskSeriesUnit::getCycleSubspan).map(CycleSubspan::getId)
                .collect(Collectors.toMap(
                        key -> key,
                        key -> ""
                ));
        Integer requiredNumberOfPeriods = deliveryAllocations.stream().map(deliveryAllocation -> (deliveryAllocation.getSize() * deliveryAllocation.getCount())).reduce(Integer::sum).orElse(0);

        String cycleName = ElectiveDTO.getSubjectDescription(workProjectSeries.getServiceProductCycleSchema().getWorkTaskType()) +
                ", Year " +
                workProjectSeries.getServiceProductCycleSchema().getKnowledgeLevel().getLevelOrdinal();
        UUID id = workProjectSeries.getId();
        @NotNull String knowledgeDomain = workProjectSeries.getServiceProductCycleSchema().getKnowledgeDomain().getName();
        List<Long> list = workTaskSeriesUnits.stream().map(WorkTaskSeriesUnit::getWorkTaskSeries).map(WorkTaskSeries::getProviderRole).map(ProviderRole::getId).toList();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), list, requiredNumberOfPeriods, cycleName, knowledgeDomain, id.toString() );
    }
}
