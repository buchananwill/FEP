package com.futuredyme.Sandbox;

import com.futuredyme.Data.Scheduling.Constants;
import com.futuredyme.Data.Scheduling.Models.TimeSpan;
import com.futuredyme.Data.Scheduling.Cycle;
import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

public class JuddTimetableConstants {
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

    public static Cycle buildTimetable() {
        Map<LocalTime, TimeSpan> timeDivisionMap = new HashMap<>();

        Cycle juddCycle = new Cycle(14);
        for (int week = 0; week < juddCycle.getCycleLengthInWeeks(); week++) {
            for (int dayValue = 0; dayValue < getSchoolDays().length; dayValue++) {
                DayOfWeek day = getSchoolDays()[dayValue];
                for (int period = 0; period < NUMBER_OF_PERIODS; period++) {
                    LocalTime periodStartTime = getPeriodStartTime(week, day, period);
                    LocalTime periodEndTime = getPeriodEndTime(week, day, period);
                    TimeSpan timeSpan = timeDivisionMap.computeIfAbsent(periodStartTime, k -> new TimeSpan(periodStartTime, periodEndTime));

                    juddCycle.addPeriod(new CycleTimeSpan(
                            timeSpan,
                            (week * DayOfWeek.values().length + dayValue)
                    ));
                }
            }
        }

        juddCycle.addValidLessonTimeSize(1);
        juddCycle.addValidLessonTimeSize(2);

        return juddCycle;
    }
}
