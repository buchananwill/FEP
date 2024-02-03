package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Timetables.Models.TimeSpan;
import com.futuredyme.GenericData.Timetables.Models.Cycle;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.Sandbox.CycleModelGenerator;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;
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

        juddCycle.addValidSubspanGroupSize(1);
        juddCycle.addValidSubspanGroupSize(2);

        Set<LocalTime> exceptionTimes = Set.of(
                LocalTime.of(9, 40),
                LocalTime.of(10, 25)
        );

        Function<List<CycleSubspan>, Boolean> continuousLessonCalculator = CycleModelGenerator.getContinuousLessonCalculator(juddCycle, exceptionTimes);


        Set<CycleSubspanGroup> validCycleSubspanGroups = juddCycle.getValidCycleSubspanGroupSizes().stream()
                .flatMap(size -> IntStream.range(0, juddCycle.getCycleSubSpans().size() - size + 1)
                        .mapToObj(i -> juddCycle.getCycleSubSpans().subList(i, i + size))
                        .filter(continuousLessonCalculator::apply)
                        .map(CycleSubspanGroup::new))
                .collect(Collectors.toSet());



        juddCycle.setCycleStartDay(DayOfWeek.MONDAY);

        return juddCycle;
    }


}
