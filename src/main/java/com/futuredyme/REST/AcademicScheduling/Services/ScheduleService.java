package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.REST.AcademicScheduling.DTO.ScheduleCell;
import com.futuredyme.REST.AcademicScheduling.DTO.ScheduleInstance;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.Utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduleService {

    String hql = "SELECT asub.subjectName " +
            "FROM LessonCycle as lc " +
            "JOIN lc.lessons as l " +
            "JOIN lc.course as c " +
            "JOIN c.academicSubject as asub " +
            "JOIN l.cycleTimespanCombinations as ctc " +
            "JOIN ctc.cycleSubspan as css " +
            "JOIN lc.lessonCycleEnrollments as lce " +
            "WHERE lce.person.id = :id " +
            "ORDER BY css.id";


    public ScheduleInstance getScheduleInstance(Integer id) {
        SessionFactory updateSession = HibernateDatabaseAccess.getUpdateSessionFactory();
        Session session = updateSession.openSession();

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
        ScheduleInstance scheduleInstance = new ScheduleInstance();
        scheduleInstance.setHeaderLabels(headerCells);
        List<List<ScheduleCell>> tableRows = scheduleInstance.getTableRows();
        for (int i = 0; i < 6; i++) {
            List<ScheduleCell> scheduleCells = getRowOfCells(i, scheduleCellList);
            tableRows.add(scheduleCells);
        }

        session.close();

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
