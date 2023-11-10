package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.TimeSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import com.futuredyme.Data.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
public class JuddTimetableConstants {

    private final SessionFactory sessionFactory;

    public JuddTimetableConstants(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void run() {
        this.sessionFactory.inTransaction(session -> {
            session.persist(this.buildTimetable());
            session.flush();
                }
        );
    }

    private static final int NUMBER_OF_PERIODS = 6;
    private static final int[][] PERIOD_START_TIMES = {
            {9, 10},
            {10, 0},
            {11, 20},
            {12, 10},
            {14, 0},
            {14, 50},
    };

    private static final int[][] PERIOD_END_TIMES = {
            {10, 00},
            {10, 55},
            {12, 10},
            {13, 5},
            {14, 50},
            {15, 45}
    };



    private static DayOfWeek[] getSchoolDays() {
        var schoolDays =  new DayOfWeek[5];

        schoolDays[0] = DayOfWeek.MONDAY;
        schoolDays[1] = DayOfWeek.TUESDAY;
        schoolDays[2] = DayOfWeek.WEDNESDAY;
        schoolDays[3] = DayOfWeek.THURSDAY;
        schoolDays[4] = DayOfWeek.FRIDAY;

        return schoolDays;
    }


    private static LocalTime getPeriodStartTime(int week, DayOfWeek day, int period) {
        int hour;
        int minute;
        LocalTime startTime = null;

        if (day != DayOfWeek.MONDAY) {
            hour = PERIOD_START_TIMES[period][0];
            minute = PERIOD_START_TIMES[period][1];
            startTime = LocalTime.of(hour, minute);
        }

        if (day == DayOfWeek.MONDAY) {
            if (period > 1) {
                hour = PERIOD_START_TIMES[period][0];
                minute = PERIOD_START_TIMES[period][1];
                startTime = LocalTime.of(hour, minute);
            }
           if (period == 1) {
               hour = 10;
               minute = 25;
               startTime = LocalTime.of(hour, minute);

           }
           if (period == 0) {
               hour = 9;
               minute = 40;
               startTime = LocalTime.of(hour, minute);
           }

        }

        return startTime;
    }


    private static LocalTime getPeriodEndTime(int week, DayOfWeek day, int period) {
        int hour;
        int minute;
        LocalTime endTime = null;

        if (day != DayOfWeek.MONDAY) {
            hour = PERIOD_END_TIMES[period][0];
            minute = PERIOD_END_TIMES[period][1];
            endTime = LocalTime.of(hour, minute);
        }

        if (day == DayOfWeek.MONDAY) {
            if (period > 1) {
                hour = PERIOD_END_TIMES[period][0];
                minute = PERIOD_END_TIMES[period][1];
                endTime = LocalTime.of(hour, minute);
            }
            if (period == 1) {
                hour = 11;
                minute = 20;
                endTime = LocalTime.of(hour, minute);

            }
            if (period == 0) {
                hour = 10;
                minute = 10;
                endTime = LocalTime.of(hour, minute);
            }


        }

        return endTime;
    }

    public Cycle buildTimetable() {
        Map<LocalTime, TimeSpan> timeDivisionMap = new HashMap<>();

        Cycle juddCycle = new Cycle(14);
        for (int week = 0; week < juddCycle.getCycleLengthInWeeks(); week++) {
            for (int dayValue = 0; dayValue < getSchoolDays().length; dayValue++) {
                DayOfWeek day = getSchoolDays()[dayValue];
                for (int period = 0; period < NUMBER_OF_PERIODS; period++) {
                    LocalTime periodStartTime = getPeriodStartTime(week, day, period);
                    LocalTime periodEndTime = getPeriodEndTime(week, day, period);
                    TimeSpan timeSpan = timeDivisionMap.computeIfAbsent(periodStartTime, k -> new TimeSpan(periodStartTime, periodEndTime));

                    juddCycle.addCycleTimeSpan(new CycleSubSpan(
                            timeSpan,
                            (week * DayOfWeek.values().length + dayValue)
                    ));
                }
            }
        }

        juddCycle.addValidLessonTimeSize(1);
        juddCycle.addValidLessonTimeSize(2);

        Function<List<CycleSubSpan>, Boolean> continuousLessonCalculator = getContinuousLessonCalculator(juddCycle);


        Set<CombinedCycleSubSpan> validCombinedCycleSubSpans = juddCycle.getValidCombinedCycleSubSpanSizes().stream()
                .flatMap(size -> IntStream.range(0, juddCycle.getCycleSubSpans().size() - size + 1)
                        .mapToObj(i -> juddCycle.getCycleSubSpans().subList(i, i + size))
                        .filter(continuousLessonCalculator::apply)
                        .map(CombinedCycleSubSpan::new))
                .collect(Collectors.toSet());

        juddCycle.setValidCombinedCycleTimeSpans(validCombinedCycleSubSpans);

        juddCycle.setCycleStartDay(DayOfWeek.MONDAY);

        return juddCycle;
    }

    private static Function<List<CycleSubSpan>, Boolean> getContinuousLessonCalculator(Cycle cycle){
        BiFunction<CycleSubSpan, CycleSubSpan, Duration> shortestDurationCalculator = getShortestDurationCalculator(cycle);
        return (cycleTimeSpanList -> {
            Duration epsilon = Duration.ofSeconds(1);
            Collections.sort(cycleTimeSpanList);
            for (int period = 0; period < cycleTimeSpanList.size() - 1; period++) {
                CycleSubSpan period1 = cycleTimeSpanList.get(period);
                CycleSubSpan period2 = cycleTimeSpanList.get(period + 1);
                if ((period1.getZeroIndexedCycleDay() != period2.getZeroIndexedCycleDay()) ||
                        (epsilon.minus(shortestDurationCalculator.apply(period1, period2)).isNegative()
                        )
                ) return false;
                if (cycleTimeSpanList.size()>1) {
                    if (period1.getStartTime().equals(LocalTime.of(9, 40))) return false;
                    if (period1.getStartTime().equals(LocalTime.of(10, 25))) return false;
                }
            }
            return true;
        });
    }


    private static BiFunction<CycleSubSpan, CycleSubSpan, Duration> getShortestDurationCalculator(Cycle cycle){
        return ((cycleTimeSpan1, cycleTimeSpan2) -> {
            if (cycleTimeSpan1.equals(cycleTimeSpan2)) return Duration.ofSeconds(cycle.getCycleLengthInSeconds()-cycleTimeSpan1.getDuration().toSeconds());

            CycleSubSpan firstPeriod = cycleTimeSpan1.compareTo(cycleTimeSpan2) < 0 ? cycleTimeSpan1 : cycleTimeSpan2;
            CycleSubSpan secondPeriod = firstPeriod == cycleTimeSpan1 ? cycleTimeSpan2 : cycleTimeSpan1;

            Duration durationForwards = Duration.between(firstPeriod.getEndTime(), secondPeriod.getStartTime());
            Duration durationBackwards = Duration.between(secondPeriod.getEndTime(), firstPeriod.getStartTime());

            int daysDifference = secondPeriod.getZeroIndexedCycleDay() - firstPeriod.getZeroIndexedCycleDay();
            int weekDifference = secondPeriod.getZeroIndexedWeekNumber() - firstPeriod.getZeroIndexedWeekNumber();
            int totalDaysForwards = daysDifference + weekDifference * 7;
            int totalDaysWrapped = cycle.getCycleLengthInDays() - totalDaysForwards;

            Duration totalTimeForwards = Duration.ofSeconds(durationForwards.toSeconds()).plusDays(totalDaysForwards);
            Duration totalTimeBackwards = Duration.ofSeconds(durationBackwards.toSeconds()).plusDays(totalDaysWrapped);

            return totalTimeForwards.compareTo(totalTimeBackwards) < 0 ? totalTimeForwards : totalTimeBackwards;
        });
    }

}
