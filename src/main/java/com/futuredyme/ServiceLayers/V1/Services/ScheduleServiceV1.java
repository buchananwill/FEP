package com.futuredyme.ServiceLayers.V1.Services;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Dto.Bespoke.*;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScheduleServiceV1 {

    private final SessionFactory sessionFactory;

    public ScheduleServiceV1(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }


    /**
 * Needs only one cycleSubspan ID, and the schedule ID.
 * TODO Modify Function to operation of a supplied set of ids, rather than fetching them internally.
 * */
    public List<LessonCycleDTO> invertPeriodsInADouble(List<Long> swapData) {
        int returnCode = 500;
        Long scheduleId = swapData.get(2);
        Long firstPeriod = swapData.get(0);
        Transaction tx = null;
        swapData.forEach(swapDatum -> System.out.println("Datum: " + swapDatum));
        List<LessonCycleDTO> updatedLessonCycles = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            CycleSubspan firstCycleSubspan = Find.findCycleSubspanById(session, (long) firstPeriod);

            // Get the joins with the first period involved
            List<CycleSubspanJoin> firstListOfJoins = Find.findCycleSubspanJoinsBySubspanId(session, firstPeriod);

            Set<UUID> cycleSubspanGroupIdSet = firstListOfJoins.stream().map(CycleSubspanJoin::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());

            // Get all the groups from these joins
            List<CycleSubspanGroup> cycleSubspanGroupsByIds = Find.findCycleSubspanGroupsByIds(session, cycleSubspanGroupIdSet);

            Set<UUID> groupIdSet = cycleSubspanGroupsByIds.stream().map(CycleSubspanGroup::getId).collect(Collectors.toSet());

            // Get all the joins pertaining to any of these groups
            List<CycleSubspanJoin> cycleSubspanJoinsByGroupIds = Find.findCycleSubspanJoinsByGroupIds(session, groupIdSet);

            // Group the joins according to their group.
            Map<CycleSubspanGroup, List<CycleSubspanJoin>> cycleSubspanGroupListMap = cycleSubspanJoinsByGroupIds.stream().collect(Collectors.groupingBy(CycleSubspanJoin::getCycleSubspanGroup));

            // Find the first singleton Group
            CycleSubspanGroup firstCycleSubspanGroup = cycleSubspanGroupListMap.entrySet().stream().filter(entry -> entry.getValue().size() == 1).findFirst().orElseThrow().getKey();

            // Find the group with two joins
            Optional<Map.Entry<CycleSubspanGroup, List<CycleSubspanJoin>>> cycleSubspanGroupListEntry = cycleSubspanGroupListMap.entrySet().stream().filter(entry -> entry.getValue().size() == 2).findFirst();

            // We should have precisely two cycleSubspans, which are part of a double.
            List<CycleSubspan> cycleSubspans = cycleSubspanGroupListEntry.orElseThrow().getValue().stream().map(CycleSubspanJoin::getCycleSubspan).distinct().sorted().toList();

            // Find second singleton group
            CycleSubspan secondCycleSubspan = cycleSubspans.get(0).equals(firstCycleSubspan) ? cycleSubspans.get(1) : cycleSubspans.get(0);
            List<CycleSubspanJoin> secondListOfJoins = Find.findCycleSubspanJoinsBySubspanId(session, secondCycleSubspan.getId());
            Set<UUID> secondGroupIdSet = secondListOfJoins.stream().map(CycleSubspanJoin::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());
            List<CycleSubspanJoin> secondCompleteJoinsList = Find.findCycleSubspanJoinsByGroupIds(session, secondGroupIdSet);
            Map<CycleSubspanGroup, List<CycleSubspanJoin>> secondGroupListMap = secondCompleteJoinsList.stream().collect(Collectors.groupingBy(CycleSubspanJoin::getCycleSubspanGroup));
            CycleSubspanGroup secondCycleSubspanGroup = secondGroupListMap.entrySet().stream().filter(entry -> entry.getValue().size() == 1).findFirst().orElseThrow().getKey();


            List<WorkTaskSeries> workTaskSeriesList1 = Find.findServiceProductsFromCycleSubspanGroupAndScheduleId(session, firstCycleSubspanGroup, scheduleId);
            List<WorkTaskSeries> workTaskSeriesList2 = Find.findServiceProductsFromCycleSubspanGroupAndScheduleId(session, secondCycleSubspanGroup, scheduleId);

            List<WorkTaskSeries> workTaskSeries = new ArrayList<>(workTaskSeriesList1);
            workTaskSeries.addAll(workTaskSeriesList2);
            Set<Long> serviceProductIdSet = workTaskSeries.stream().map(WorkTaskSeries::getId).collect(Collectors.toSet());

            // Find and remove the deliveries.
            List<WorkTaskSeriesUnit> serviceProductDeliveriesByServiceProductIds = Find.findServiceProductDeliveriesByServiceProductIds(session, serviceProductIdSet);
            serviceProductDeliveriesByServiceProductIds.forEach(session::remove);
            session.flush();

            // Replace the new deliveries.
            replaceAllDeliveries(workTaskSeriesList1, secondCycleSubspanGroup);
            replaceAllDeliveries(workTaskSeriesList2, firstCycleSubspanGroup);

            // Retrieve the data for the Service Product Cycles.
            Set<UUID> serviceProductSeriesIdSet = workTaskSeries.stream().map(WorkTaskSeries::getWorkProjectSeries).map(WorkProjectSeries::getId).collect(Collectors.toSet());
            List<WorkProjectSeries> workProjectSeriessById = Find.findServiceProductCyclesById(session, serviceProductSeriesIdSet);
            Map<WorkProjectSeries, List<WorkTaskSeriesUnit>> serviceProductSeriesListMap = Find.findServiceProductDeliveriesByServiceProductCycleIdSet(session, serviceProductSeriesIdSet).stream().collect(Collectors.groupingBy(spd -> spd.getWorkTaskSeries().getWorkProjectSeries()));
            Map<WorkProjectSeries, UUID> serviceProductSeriesToSchemaIdMap = serviceProductSeriesListMap.keySet().stream().collect(Collectors.toMap(
                    Function.identity(),
                    serviceProductSeries -> serviceProductSeries.getWorkProjectSeriesSchema().getId()
            ));
            Map<UUID, List<DeliveryAllocation>> deliveryAllocationsByServiceProductCycleSchemaIds = Find.findDeliveryAllocationsByServiceProductCycleSchemaIds(session, new HashSet<>(serviceProductSeriesToSchemaIdMap.values()));

            // Map the data to the LessonCycleDTOs
            workProjectSeriessById.stream().map(serviceProductSeries -> LessonCycleDTO.extractLessonCycleDTOWithMaps(serviceProductSeries, serviceProductSeriesListMap, serviceProductSeriesToSchemaIdMap, deliveryAllocationsByServiceProductCycleSchemaIds)).forEach(updatedLessonCycles::add);

            session.flush();
            returnCode = 201;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
        }
        return updatedLessonCycles;
    }

    private static List<WorkTaskSeriesUnit> replaceAllDeliveries(List<WorkTaskSeries> workTaskSeriesList, CycleSubspanGroup cycleSubspanGroup) {
        List<WorkTaskSeriesUnit> updatedDeliveries = new ArrayList<>();
        for (WorkTaskSeries workTaskSeries : workTaskSeriesList) {
            workTaskSeries.setCycleSubSpanGroup(cycleSubspanGroup);
            updatedDeliveries.addAll(workTaskSeries.generateDeliveries());
        }
        return updatedDeliveries;
    }


}
