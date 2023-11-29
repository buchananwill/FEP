package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProduct;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.*;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.Utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    private final SessionFactory sessionFactory;

    public ScheduleService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<LessonCycleDTO> getAllLessonCycles(Integer id) {
        List<LessonCycleDTO> responseList = new ArrayList<>();
        sessionFactory.inTransaction(session -> {
            List<ServiceProductCycle> fromServiceProductCycle = session.createSelectionQuery("from ServiceProductCycle spc " +
                            "inner join Schedule s on spc.schedule = s " +
                            "where s.id = :id", ServiceProductCycle.class)
                    .setParameter("id", id)
                    .getResultList();

            fromServiceProductCycle.stream().map(this::extractLessonCycleDTO).forEach(responseList::add);

        });
        responseList.sort(Comparator.comparing(LessonCycleDTO::name));
        return responseList;
    }

    public List<LessonCycleDTO> swapTwoPeriods(List<Integer> swapData) {
        Integer scheduleId = swapData.get(2);
        Transaction tx = null;
        swapData.forEach(swapDatum -> System.out.println("Datum: " + swapDatum));
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            CycleSubspan cycleSubspan = session.createSelectionQuery("from CycleSubspan css " +
                            "where css.id = :id1", CycleSubspan.class)
                    .setParameter("id1", swapData.get(0))
                    .uniqueResult();
            List<CycleSubspanGroup> cycleSubspanGroups = cycleSubspan.getCycleSubspanJoins().stream()
                    .map(CycleSubspanJoin::getCycleSubspanGroup)
                    .filter(cycleSubspanGroup -> cycleSubspanGroup.getSize() == 2)
                    .map(CycleSubspanGroup::getCycleSubspanJoins)
                    .flatMap(Set::stream)
                    .map(CycleSubspanJoin::getCycleSubspan)
                    .map(CycleSubspan::getCycleSubspanJoins)
                    .flatMap(Set::stream)
                    .map(CycleSubspanJoin::getCycleSubspanGroup)
                    .filter(cycleSubspanGroup -> cycleSubspanGroup.getSize() == 1)
                    .distinct()
                    .toList();
            if (cycleSubspanGroups.size() == 2) {
                CycleSubspanGroup cycleSubspanGroup1 = cycleSubspanGroups.get(0);
                CycleSubspanGroup cycleSubspanGroup2 = cycleSubspanGroups.get(1);
                List<ServiceProduct> serviceProductList1 = session.createSelectionQuery("from ServiceProduct sp " +
                                "join CycleSubspanGroup csg on sp.cycleSubSpanGroup = csg " +
                                "join Schedule s on sp.schedule = s " +
                                "where csg = :group1 " +
                                "and s.id = :scheduleId", ServiceProduct.class)
                        .setParameter("group1", cycleSubspanGroup1)
                        .setParameter("scheduleId", scheduleId)
                        .getResultList();
                List<ServiceProduct> serviceProductList2 = session.createSelectionQuery("from ServiceProduct sp " +
                                "join CycleSubspanGroup csg on sp.cycleSubSpanGroup = csg " +
                                "join Schedule s on sp.schedule = s " +
                                "where csg = :group2 " +
                                "and s.id = :scheduleId", ServiceProduct.class)
                        .setParameter("group2", cycleSubspanGroup2)
                        .setParameter("scheduleId", scheduleId)
                        .getResultList();
                serviceProductList1.forEach(serviceProduct -> serviceProduct.setCycleSubSpanGroup(cycleSubspanGroup2));
                serviceProductList2.forEach(serviceProduct -> serviceProduct.setCycleSubSpanGroup(cycleSubspanGroup1));
            }
            session.flush();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
        }
        return getAllLessonCycles(scheduleId);
    }

    private LessonCycleDTO extractLessonCycleDTO(ServiceProductCycle serviceProductCycle) {
        Map<Long, String> periodIdToVenuAssignmentUuidMap = serviceProductCycle.getAllSubspans().stream().map(CycleSubspan::getId).collect(Collectors.toMap(
                key -> key,
                key -> ""
        ));
        int requiredNumberOfPeriods = serviceProductCycle.getServiceProductCycleSchema().getSpanAllocationsPerCycle();
        String cycleName = serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain().getName() +
                ", Year " +
                serviceProductCycle.getServiceProductCycleSchema().getKnowledgeLevel().getLevelOrdinal();
        UUID id = serviceProductCycle.getId();
        KnowledgeDomain knowledgeDomain = serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain();
        List<Integer> list = serviceProductCycle.getAllProducts().stream().map(ServiceProduct::getProviderPartyRole).map(ProviderPartyRole::getId).toList();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), list, requiredNumberOfPeriods, cycleName, knowledgeDomain.getName(), id.toString() );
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


    public ScheduleInstance getScheduleInstance(Integer userRoleId) {
        Session session = sessionFactory.openSession();

        ScheduleInstance scheduleInstance = null;
        try {
            List<String> cellContentList = session.createSelectionQuery(
                            "select sptn " +
                                    " from ServiceProductCycle as spc " +
                                    "join spc.serviceProducts as sp " +
                                    "join spc.serviceProductCycleSchema as spcs " +
                                    "join spcs.serviceProductType.name as sptn " +
                                    "join sp.cycleSubSpanGroup as csg " +
                                    "join CycleSubspanJoin as csj on csj.cycleSubspanGroup = csg " +
                                    "join csj.cycleSubspan as css " +
                                    "join spc.serviceProductCycleEnrollments as esur " +
                                    "where esur.userPartyRole.id = :id " +
                                    "order by css.id", String.class)
                    .setParameter("id", userRoleId)
                    .getResultList();

            List<ScheduleCell> scheduleCellList = cellContentList.stream().map(subjectName -> {
                ScheduleCell scheduleCell = new ScheduleCell();
                scheduleCell.setPrincipalValue(StringUtils.toTitleCase(subjectName));
                scheduleCell.setLeftBottom("Te.");
                scheduleCell.setRightBottom("Rm.");
                return scheduleCell;
            }).toList();

            List<String> headerCells = new ArrayList<>();
            headerCells.add("Period");
            for (int i = 0; i < 10; i++) {
                int dayValue = i % 5 + 1;
                headerCells.add(DayOfWeek.of(dayValue).toString());
            }
            scheduleInstance = new ScheduleInstance();
            scheduleInstance.setHeaderLabels(headerCells);
            List<List<ScheduleCell>> tableRows = scheduleInstance.getTableRows();
            for (int i = 0; i < 6; i++) {
                List<ScheduleCell> scheduleCells = getRowOfCells(i, scheduleCellList);
                tableRows.add(scheduleCells);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
        session.close();

        }

        return scheduleInstance;

    }

    public void exchangeServiceProductCycleSubspanGroups(Integer scheduleId, Integer cycleSubspanGroupId1, Integer cycleSubspanGroupId2) {
        try (Session session = sessionFactory.openSession()) {
            List<CycleSubspanJoin> cycleSubspanJoins = HibernateQuery.getCycleSubspanJoins(session);
            Set<CycleSubspanGroup> collect = cycleSubspanJoins.stream().map(CycleSubspanJoin::getCycleSubspanGroup).collect(Collectors.toSet());
            CycleSubspanGroup cycleSubspanGroup1 = collect.stream().filter(cycleSubspanGroup -> cycleSubspanGroup.getId().equals(cycleSubspanGroupId1)).findFirst().orElseThrow();
            CycleSubspanGroup cycleSubspanGroup2 = collect.stream().filter(cycleSubspanGroup -> cycleSubspanGroup.getId().equals(cycleSubspanGroupId2)).findFirst().orElseThrow();
            List<ServiceProduct> serviceProductsByCycleSubspanId1 = HibernateQuery.findServiceProductsByCycleSubspanId(session, cycleSubspanGroupId1);
            List<ServiceProduct> serviceProductsByCycleSubspanId2 = HibernateQuery.findServiceProductsByCycleSubspanId(session, cycleSubspanGroupId2);
            serviceProductsByCycleSubspanId1.stream().filter(serviceProduct -> serviceProduct.getScheduleVersion().getId().equals(scheduleId)).forEach(serviceProduct -> serviceProduct.setCycleSubSpanGroup(cycleSubspanGroup2));
            serviceProductsByCycleSubspanId2.stream().filter(serviceProduct -> serviceProduct.getScheduleVersion().getId().equals(scheduleId)).forEach(serviceProduct -> serviceProduct.setCycleSubSpanGroup(cycleSubspanGroup1));
        }
    }

    @NotNull
    private static List<ScheduleCell> getRowOfCells(int rowIndex, List<ScheduleCell> scheduleCellList) {
        List<ScheduleCell> scheduleCells = new ArrayList<>();
        ScheduleCell rowLabelCell = new ScheduleCell();
        rowLabelCell.setPrincipalValue(String.valueOf(rowIndex +1));
        rowLabelCell.setLeftBottom("Te.");
        rowLabelCell.setRightBottom("Rm.");
        scheduleCells.add(rowLabelCell);
        for (int j = 0; j < 10; j++) {
            ScheduleCell scheduleCell = scheduleCellList.get(rowIndex + j * 6);
            scheduleCells.add(scheduleCell);
        }
        return scheduleCells;
    }
}
