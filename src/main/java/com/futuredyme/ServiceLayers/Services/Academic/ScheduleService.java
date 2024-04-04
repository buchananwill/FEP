package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Time.CycleSubspanJoin;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.ServiceLayers.Dto.Bespoke.*;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import com.futuredyme.ServiceLayers.Dto.Generic.Parameterized.CellDataAndMetaData;
import com.futuredyme.ServiceLayers.Dto.Generic.Parameterized.TabularDTO;
import com.futuredyme.Utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    private final SessionFactory sessionFactory;

    public ScheduleService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<LessonCycleDTO> getAllLessonCycles(Long scheduleId) {
        List<LessonCycleDTO> responseList = new ArrayList<>();
        sessionFactory.inTransaction(session -> {
            List<WorkTaskSeriesUnit> serviceProductDeliveriesByScheduleId = Find.findServiceProductDeliveriesByScheduleId(session, scheduleId);

            Map<WorkProjectSeries, List<WorkTaskSeriesUnit>> serviceProductSeriesListMap = serviceProductDeliveriesByScheduleId.stream().collect(Collectors.groupingBy(serviceProductDelivery -> serviceProductDelivery.getWorkTaskSeries().getWorkProjectSeries()));

            List<WorkProjectSeries> workProjectSeriessById = Find.findServiceProductCyclesById(session, serviceProductSeriesListMap.keySet().stream().map(WorkProjectSeries::getId).collect(Collectors.toSet()));

            Map<WorkProjectSeries, UUID> serviceProductSeriesToSchemaUUIDMap = workProjectSeriessById.stream().collect(Collectors.toMap(
                    item -> item,
                    item -> item.getServiceProductCycleSchema().getId()
            ));

            Map<UUID, List<DeliveryAllocation>> deliveryAllocationsByServiceProductCycleSchemaIds = Find.findDeliveryAllocationsByServiceProductCycleSchemaIds(session, new HashSet<>(serviceProductSeriesToSchemaUUIDMap.values()));

            workProjectSeriessById.stream().map(serviceProductSeries -> LessonCycleDTO.extractLessonCycleDTOWithMaps(serviceProductSeries, serviceProductSeriesListMap, serviceProductSeriesToSchemaUUIDMap, deliveryAllocationsByServiceProductCycleSchemaIds)).forEach(responseList::add);

        });
        responseList.sort(Comparator.comparing(LessonCycleDTO::name));
        return responseList;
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

            Set<Long> cycleSubspanGroupIdSet = firstListOfJoins.stream().map(CycleSubspanJoin::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());

            // Get all the groups from these joins
            List<CycleSubspanGroup> cycleSubspanGroupsByIds = Find.findCycleSubspanGroupsByIds(session, cycleSubspanGroupIdSet);

            Set<Long> groupIdSet = cycleSubspanGroupsByIds.stream().map(CycleSubspanGroup::getId).collect(Collectors.toSet());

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
            Set<Long> secondGroupIdSet = secondListOfJoins.stream().map(CycleSubspanJoin::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());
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
                    serviceProductSeries -> serviceProductSeries.getServiceProductCycleSchema().getId()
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

    private static CycleSubspanGroup getCycleSubspanGroup(Map<Integer, List<CycleSubspanJoin>> groupIdToJoinsMap, int sizeOfGroup) {
        Map.Entry<Integer, List<CycleSubspanJoin>> integerListEntry = groupIdToJoinsMap.entrySet().stream().filter(csjEntry -> csjEntry.getValue().size() == sizeOfGroup).findFirst().orElseThrow();
        return integerListEntry.getValue().get(0).getCycleSubspanGroup();
    }

    @NotNull
    private static Map<Long, List<CycleSubspanJoin>> getCycleSubspanGroupIdListMap(List<CycleSubspanJoin> cycleSubspanJoinList) {
        Map<Long, List<CycleSubspanJoin>> groupIdToJoinsMap = cycleSubspanJoinList.stream().collect(Collectors.groupingBy(csj -> csj.getCycleSubspanGroup().getId()));
        return groupIdToJoinsMap;
    }

    private static List<WorkTaskSeriesUnit> replaceAllDeliveries(List<WorkTaskSeries> workTaskSeriesList, CycleSubspanGroup cycleSubspanGroup) {
        List<WorkTaskSeriesUnit> updatedDeliveries = new ArrayList<>();
        for (WorkTaskSeries workTaskSeries : workTaskSeriesList) {
            workTaskSeries.setCycleSubSpanGroup(cycleSubspanGroup);
            updatedDeliveries.addAll(workTaskSeries.generateDeliveries());
        }
        return updatedDeliveries;
    }

    private void clearAllDeliveries(List<WorkTaskSeries> workTaskSeriesList, Session session) {
        workTaskSeriesList.stream().map(WorkTaskSeries::clearDeliveries).flatMap(Set::stream).forEach(session::remove);
        session.flush();
    }

    public TabularDTO<String, PeriodDTO> getAllPeriodsInCycle() {
        List<CellDataAndMetaData<PeriodDTO>> responseList = new ArrayList<>();
        TabularDTO<String, PeriodDTO> responseObject = new TabularDTO<>(0, 0, new ArrayList<>(), new ArrayList<>());
        Transaction tx = null;
        try (Session session = sessionFactory.openSession();) {
            tx = session.beginTransaction();
            List<CycleSubspan> fromCycleSubspan = session.createSelectionQuery("from CycleSubspan ", CycleSubspan.class)
                    .getResultList();
            tx.commit();

            if (fromCycleSubspan.isEmpty()) return responseObject;
            List<CycleSubspan> toSort = new ArrayList<>(fromCycleSubspan);
            toSort.sort(Comparator.naturalOrder());
            int row = 0;
            int maxRow = 0;
            int col = 0;
            int currentDay = toSort.get(0).getZeroIndexedCycleDay();
            List<String> headerData = new ArrayList<>();
            headerData.add(toSort.get(0).getDayOfWeek().toString() + " (" + col + ")");
            for (CycleSubspan cycleSubSpan : toSort) {
                if (cycleSubSpan.getZeroIndexedCycleDay() != currentDay) {
                    maxRow = Math.max(maxRow, row);
                    col++;
                    row = 0;
                    currentDay = cycleSubSpan.getZeroIndexedCycleDay();
                    headerData.add(cycleSubSpan.getDayOfWeek().toString() + " (" + col + ")");
                }
                PeriodDTO periodDTO = new PeriodDTO(cycleSubSpan.getId())
                        .setDayOfCycle(cycleSubSpan.getZeroIndexedCycleDay())
                        .setCycleLengthInDays(cycleSubSpan.getParentCycle().getCycleLengthInDays())
                        .setStartTime(cycleSubSpan.getStartTime())
                        .setEndTime(cycleSubSpan.getEndTime())
                        .setDayOfWeek(cycleSubSpan.getDayOfWeek().toString())
                        .setDescription("P" + (row+1));
                responseList.add(new CellDataAndMetaData<>(periodDTO, row, col));
                    row++;
            }

            responseObject = new TabularDTO<>(maxRow, headerData.size(), headerData, responseList);


        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException(e);
        }
        return responseObject;
    }


    public ScheduleInstance getScheduleInstance(Long userRoleId) {
        Session session = sessionFactory.openSession();

        ScheduleInstance scheduleInstance = null;
        try {
            List<String> cellContentList = session.createSelectionQuery(
                            "select sptn " +
                                    " from WorkProjectSeries as wps " +
                                    "join wps.workTaskSeries as wts " +
                                    "join wps.workProjectSeriesSchema as spcs " +
                                    "join spcs.workTaskType.name as sptn " +
                                    "join wts.cycleSubSpanGroup as csg " +
                                    "join CycleSubspanJoin as csj on csj.cycleSubspanGroup = csg " +
                                    "join csj.cycleSubspan as css " +
                                    "join wps.workProjectSeriesEnrollments as esur " +
                                    "where esur.userRole.id = :id " +
                                    "order by css.id", String.class)
                    .setParameter("id", userRoleId)
                    .getResultList();

            List<ScheduleCellDTO> scheduleCellDTOList = cellContentList.stream().map(subjectName -> {
                ScheduleCellDTO scheduleCellDTO = new ScheduleCellDTO();
                scheduleCellDTO.setPrincipalValue(StringUtils.toTitleCase(subjectName));
                scheduleCellDTO.setLeftBottom("Te.");
                scheduleCellDTO.setRightBottom("Rm.");
                return scheduleCellDTO;
            }).toList();

            List<String> headerCells = new ArrayList<>();
            headerCells.add("Period");
            for (int i = 0; i < 10; i++) {
                int dayValue = i % 5 + 1;
                headerCells.add(DayOfWeek.of(dayValue).toString());
            }
            scheduleInstance = new ScheduleInstance();
            scheduleInstance.setHeaderLabels(headerCells);
            List<List<ScheduleCellDTO>> tableRows = scheduleInstance.getTableRows();
            for (int i = 0; i < 6; i++) {
                List<ScheduleCellDTO> scheduleCellDTOS = getRowOfCells(i, scheduleCellDTOList);
                tableRows.add(scheduleCellDTOS);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
        session.close();

        }

        return scheduleInstance;

    }

    @NotNull
    private static List<ScheduleCellDTO> getRowOfCells(int rowIndex, List<ScheduleCellDTO> scheduleCellDTOList) {
        List<ScheduleCellDTO> scheduleCellDTOS = new ArrayList<>();
        ScheduleCellDTO rowLabelCell = new ScheduleCellDTO();
        rowLabelCell.setPrincipalValue(String.valueOf(rowIndex +1));
        rowLabelCell.setLeftBottom("Te.");
        rowLabelCell.setRightBottom("Rm.");
        scheduleCellDTOS.add(rowLabelCell);
        for (int j = 0; j < 10; j++) {
            ScheduleCellDTO scheduleCellDTO = scheduleCellDTOList.get(rowIndex + j * 6);
            scheduleCellDTOS.add(scheduleCellDTO);
        }
        return scheduleCellDTOS;
    }

    public List<Long> getListOfScheduleIds() {
        List<Long> responseList = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {
            session.createSelectionQuery("from Schedule ", Schedule.class)
                    .getResultList()
                    .forEach(schedule -> responseList.add(schedule.getId()));
        }
        return responseList;
    }

    public List<LessonEnrollmentDTO> getServiceProductEnrollments(Integer scheduleId, Integer studentId) {
        List<LessonEnrollmentDTO> responseList = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {
            List<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments = Find.findServiceProductEnrollmentsByScheduleIdAndUserRoleId(session, scheduleId, studentId);
            workTaskSeriesUnitEnrollments.stream().map(LessonEnrollmentDTO::extract).forEach(responseList::add);
        }
        return responseList;
    }
}
