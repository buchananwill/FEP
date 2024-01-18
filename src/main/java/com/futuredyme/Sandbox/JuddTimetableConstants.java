package com.futuredyme.Sandbox;

import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Scheduling.Models.TimeSpan;
import com.futuredyme.GenericData.Scheduling.Models.Cycle;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
@Profile("init")
public class JuddTimetableConstants {

    private final SessionFactory sessionFactory;

    public JuddTimetableConstants(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void run() {
        this.sessionFactory.inTransaction(session -> {
            Cycle cycle = this.buildTimetable();
            cycle.getValidCycleSubspanGroups().forEach(session::persist);
            List<TimeSpan> list = cycle.getCycleSubSpans().stream()
                    .map(CycleSubspan::getTimeSpan).toList();

            list.forEach(session::persist);
            session.persist(cycle);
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
               hour = 10;
               minute = 10;
               startTime = LocalTime.of(hour, minute);
           }
           if (period == 2) {
               hour = 11;
               minute = 15;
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
                minute = 15;
                endTime = LocalTime.of(hour, minute);

            }
            if (period == 0) {
                hour = 10;
                minute = 25;
                endTime = LocalTime.of(hour, minute);
            }
            if (period == 2) {
                hour = 12;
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

                    juddCycle.addCycleSubspan(new CycleSubspan(
                            timeSpan,
                            (week * DayOfWeek.values().length + dayValue),
                            "Period " + period,
                            juddCycle
                    ));
                }
            }
        }

        juddCycle.addValidLessonTimeSize(1);
        juddCycle.addValidLessonTimeSize(2);

        Function<List<CycleSubspan>, Boolean> continuousLessonCalculator = getContinuousLessonCalculator(juddCycle);


        Set<CycleSubspanGroup> validCycleSubspanGroups = juddCycle.getValidCycleSubspanGroupSizes().stream()
                .flatMap(size -> IntStream.range(0, juddCycle.getCycleSubSpans().size() - size + 1)
                        .mapToObj(i -> juddCycle.getCycleSubSpans().subList(i, i + size))
                        .filter(continuousLessonCalculator::apply)
                        .map(CycleSubspanGroup::new))
                .collect(Collectors.toSet());



        juddCycle.setCycleStartDay(DayOfWeek.MONDAY);

        return juddCycle;
    }

    private static Function<List<CycleSubspan>, Boolean> getContinuousLessonCalculator(Cycle cycle){
        BiFunction<CycleSubspan, CycleSubspan, Duration> shortestDurationCalculator = getShortestDurationCalculator(cycle);
        return (cycleTimeSpanList -> {
            Duration epsilon = Duration.ofSeconds(1);
            Collections.sort(cycleTimeSpanList);
            for (int period = 0; period < cycleTimeSpanList.size() - 1; period++) {
                CycleSubspan period1 = cycleTimeSpanList.get(period);
                CycleSubspan period2 = cycleTimeSpanList.get(period + 1);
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


    private static BiFunction<CycleSubspan, CycleSubspan, Duration> getShortestDurationCalculator(Cycle cycle){
        return ((cycleTimeSpan1, cycleTimeSpan2) -> {
            if (cycleTimeSpan1.equals(cycleTimeSpan2)) return Duration.ofSeconds(cycle.getCycleLengthInSeconds()-cycleTimeSpan1.getDuration().toSeconds());

            CycleSubspan firstPeriod = cycleTimeSpan1.compareTo(cycleTimeSpan2) < 0 ? cycleTimeSpan1 : cycleTimeSpan2;
            CycleSubspan secondPeriod = firstPeriod == cycleTimeSpan1 ? cycleTimeSpan2 : cycleTimeSpan1;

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
