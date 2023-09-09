package com.futuredyme.GUI.Utils;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.GUI.Interfaces.SchedulingAction;
import com.futuredyme.GUI.Panels.CycleBoxJP;
import com.futuredyme.GUI.Panels.PeriodJP;
import com.futuredyme.GUI.Panels.TallJP;
import com.futuredyme.GUI.Panels.WideJP;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class CycleBoxJPFactory {
    private final Timetable timetable;

    private final SchedulingAction schedulingAction;
    private Map<PeriodJP, Worker<CycleFactory>> panelToPeriodMap;
    private Map<Worker<CycleFactory>, PeriodJP> periodToPanelMap;

    public CycleBoxJPFactory(Timetable timetable, SchedulingAction schedulingAction) {
        this.timetable = timetable;
        this.schedulingAction = schedulingAction;
    }

    private Set<DayOfWeek> getDaysOnTimetable(){
        return timetable.stream().map(TimetablePeriod::getDayOfWeek).collect(Collectors.toSet());
    }

    private int getCycleLengthInWeeks() {
        return timetable.getCycleLengthInWeeks();
    }

    public CycleBoxJP getCycleBoxPanel(Map<PeriodJP, Worker<CycleFactory>> panelToPeriodMap, Map<Worker<CycleFactory>, PeriodJP> periodToPanelMap){
        this.panelToPeriodMap = panelToPeriodMap;
        this.periodToPanelMap = periodToPanelMap;
        int numberOfDaysInCycle = timetable.getCycleLengthInDays();
        int numberOfWeeks = getCycleLengthInWeeks();
        List<List<Worker<CycleFactory>>> periodsInSetsPerDay = new ArrayList<>();
        for (int day = 0; day < numberOfDaysInCycle; day++) {
            List<Worker<CycleFactory>> periodsInDay = new ArrayList<>();
            periodsInSetsPerDay.add(periodsInDay);
        }
        timetable.stream().forEach(timetablePeriod ->
                periodsInSetsPerDay.get(timetablePeriod.getZeroIndexedCycleDay())
                        .add(timetablePeriod));
        List<List<List<Worker<CycleFactory>>>> periodsSeparatedToWeeks = new ArrayList<>();
        for (int week = 0; week < numberOfWeeks; week++) {
            List<List<Worker<CycleFactory>>> daysInWeek = new ArrayList<>();
            periodsSeparatedToWeeks.add(daysInWeek);
        }

        periodsInSetsPerDay.stream().forEach(periodList -> {
            if (!periodList.isEmpty()){
                Worker<CycleFactory> firstPeriod = periodList.get(0);
                int weekNumber = ((TimetablePeriod) firstPeriod).getZeroIndexedWeekNumber();
                if (!periodsSeparatedToWeeks.get(weekNumber).contains(periodList)) {
                    periodsSeparatedToWeeks.get(weekNumber).add(periodList);

                }
            }
        });

        List<WideJP> list = periodsSeparatedToWeeks.stream()
                .map(this::makeWideJP)
                .toList();
        return new CycleBoxJP(list);
        }



    private WideJP makeWideJP(List<List<Worker<CycleFactory>>> lists) {
        List<TallJP> list = lists.stream().map(this::makeTallJP).toList();
        return new WideJP(list);
    }

    private TallJP makeTallJP(List<Worker<CycleFactory>> periodList) {
        List<PeriodJP> list = periodList.stream().map(this::makePeriodJP).toList();
        return new TallJP(list);


    }

    private PeriodJP makePeriodJP(Worker<CycleFactory> timetablePeriod) {
        PeriodJP periodJP = new PeriodJP((TimetablePeriod) timetablePeriod, this.schedulingAction);
        periodToPanelMap.put(timetablePeriod, periodJP);
        panelToPeriodMap.put(periodJP, timetablePeriod);
        return periodJP;
    }
}

