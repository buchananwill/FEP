package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.REST.AcademicScheduling.DTO.*;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.Utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    private final SessionFactory sessionFactory;

    public ScheduleService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<LessonCycleDTO> getAllLessonCycles() {
        List<LessonCycleDTO> responseList = new ArrayList<>();
        sessionFactory.inTransaction(session -> {
            List<ServiceProductCycle> fromServiceProductCycle = session.createSelectionQuery("from ServiceProductCycle ", ServiceProductCycle.class)
                    .getResultList();

            fromServiceProductCycle.stream().map(this::extractLessonCycleDTO).forEach(responseList::add);

        });
        return responseList;
    }

    private LessonCycleDTO extractLessonCycleDTO(ServiceProductCycle serviceProductCycle) {
        Map<Long, String> periodIdToVenuAssignmentUuidMap = serviceProductCycle.getAllPeriods().stream().map(CycleSubSpan::getId).collect(Collectors.toMap(
                key -> key,
                key -> ""
        ));
        int requiredNumberOfPeriods = serviceProductCycle.getCourse().getSpanAllocationsPerCycle();
        String name = serviceProductCycle.getCourse().getServiceProductType().getName();
        String subjectName = name.length() > 9 ?  name.substring(9) : name;
        Integer id = serviceProductCycle.getId();
        String cycleName = subjectName + " " + serviceProductCycle.getCourse().getServiceProductGroup().getName();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), new ArrayList<>(), requiredNumberOfPeriods, cycleName, subjectName, id );
    }

    public static TabularDTO<String, PeriodDTO> getAllPeriodsInCycle() {
        List<CellDataAndMetaData<PeriodDTO>> responseList = new ArrayList<>();
        TabularDTO<String, PeriodDTO> responseObject = new TabularDTO<>(0, 0, new ArrayList<>(), new ArrayList<>());
        Transaction tx = null;
        try (SessionFactory sessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory(); Session session = sessionFactory.openSession();) {
            tx = session.beginTransaction();
            List<CycleSubSpan> fromCycleSubSpan = session.createSelectionQuery("from CycleSubSpan ", CycleSubSpan.class)
                    .getResultList();
            tx.commit();

            if (fromCycleSubSpan.isEmpty()) return responseObject;
            List<CycleSubSpan> toSort = new ArrayList<>(fromCycleSubSpan);
            toSort.sort(Comparator.naturalOrder());
            int row = 0;
            int maxRow = 0;
            int col = 0;
            int currentDay = toSort.get(0).getZeroIndexedCycleDay();
            List<String> headerData = new ArrayList<>();
            headerData.add(toSort.get(0).getDayOfWeek().toString() + " (" + col + ")");
            for (CycleSubSpan cycleSubSpan : toSort) {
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
                        .setDayOfWeek(cycleSubSpan.getDayOfWeek().toString());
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


    public ScheduleInstance getScheduleInstance(Integer id) {
        SessionFactory updateSession = HibernateDatabaseAccess.getUpdateSessionFactory();
        Session session = updateSession.openSession();

        ScheduleInstance scheduleInstance = null;
        try {
            List<String> cellContentList = session.createSelectionQuery(
                            "select pbas " +
                                    " from ServiceProductCycle as lc " +
                                    "join lc.combinedCycleSubspans as l " +
                                    "join lc.serviceProductCycleSchema as spcs " +
                                    "join spcs.serviceProductType.name as pbas " +
                                    "join l.cycleSubSpans as css " +
                                    "join lc.enrolledPersons as ep " +
                                    "where ep.party_id = :requestedScheduleId " +
                                    "order by css.id", String.class)
                    .setParameter("requestedScheduleId", id)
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
        updateSession.close();
        }

        return scheduleInstance;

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
