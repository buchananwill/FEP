package com.futuredyme.GUI.Utils;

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
    private Map<PeriodJP, TimetablePeriod> panelToPeriodMap;
    private Map<TimetablePeriod, PeriodJP> periodToPanelMap;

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

    public CycleBoxJP getCycleBoxPanel(Map<PeriodJP, TimetablePeriod> panelToPeriodMap, Map<TimetablePeriod, PeriodJP> periodToPanelMap){
        this.panelToPeriodMap = panelToPeriodMap;
        this.periodToPanelMap = periodToPanelMap;
        int numberOfDaysInCycle = timetable.getCycleLengthInDays();
        int numberOfWeeks = getCycleLengthInWeeks();
        List<List<TimetablePeriod>> periodsInSetsPerDay = new ArrayList<>();
        for (int day = 0; day < numberOfDaysInCycle; day++) {
            List<TimetablePeriod> periodsInDay = new ArrayList<>();
            periodsInSetsPerDay.add(periodsInDay);
        }
        timetable.stream().forEach(timetablePeriod ->
                periodsInSetsPerDay.get(timetablePeriod.getZeroIndexedCycleDay())
                        .add(timetablePeriod));
        List<List<List<TimetablePeriod>>> periodsSeparatedToWeeks = new ArrayList<>();
        for (int week = 0; week < numberOfWeeks; week++) {
            List<List<TimetablePeriod>> daysInWeek = new ArrayList<>();
            periodsSeparatedToWeeks.add(daysInWeek);
        }

        periodsInSetsPerDay.stream().forEach(periodList -> {
            if (!periodList.isEmpty()){
                TimetablePeriod firstPeriod = periodList.get(0);
                int weekNumber = firstPeriod.getZeroIndexedWeekNumber();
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



    private WideJP makeWideJP(List<List<TimetablePeriod>> lists) {
        List<TallJP> list = lists.stream().map(this::makeTallJP).toList();
        return new WideJP(list);
    }

    private TallJP makeTallJP(List<TimetablePeriod> periodList) {
        List<PeriodJP> list = periodList.stream().map(this::makePeriodJP).toList();
        return new TallJP(list);


    }

    private PeriodJP makePeriodJP(TimetablePeriod timetablePeriod) {
        PeriodJP periodJP = new PeriodJP(timetablePeriod, this.schedulingAction);
        periodToPanelMap.put(timetablePeriod, periodJP);
        panelToPeriodMap.put(periodJP, timetablePeriod);
        return periodJP;
    }
}

