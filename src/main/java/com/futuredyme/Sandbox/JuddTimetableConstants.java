package com.futuredyme.Sandbox;

import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class JuddTimetableConstants {
    private static final int NUMBER_OF_PERIODS = 7;
    private static final int[][] PERIOD_START_TIMES = {
            {8, 40},
            {9, 10},
            {10, 0},
            {11, 20},
            {12, 10},
            {14, 0},
            {14, 50},
    };

    private static final int[][] PERIOD_END_TIMES = {
            {9, 10},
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
            if (period > 2) {
                hour = PERIOD_START_TIMES[period][0];
                minute = PERIOD_START_TIMES[period][1];
                startTime = LocalTime.of(hour, minute);
            }
           if (period == 2) {
               hour = 10;
               minute = 25;
               startTime = LocalTime.of(hour, minute);

           }
           if (period == 1) {
               hour = 9;
               minute = 40;
               startTime = LocalTime.of(hour, minute);
           }
           if (period == 0) {
               hour = 8;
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
            if (period > 2) {
                hour = PERIOD_END_TIMES[period][0];
                minute = PERIOD_END_TIMES[period][1];
                endTime = LocalTime.of(hour, minute);
            }
            if (period == 2) {
                hour = 11;
                minute = 20;
                endTime = LocalTime.of(hour, minute);

            }
            if (period == 1) {
                hour = 10;
                minute = 10;
                endTime = LocalTime.of(hour, minute);
            }
            if (period == 0) {
                hour = 9;
                minute = 40;
                endTime = LocalTime.of(hour, minute);
            }

        }

        return endTime;
    }

    public static Timetable buildTimetable() {
        Timetable juddTimetable = new Timetable(2);
        for (int week = 0; week < juddTimetable.getCycleLengthInWeeks(); week++) {
            for (int dayValue = 0; dayValue < getSchoolDays().length; dayValue++) {
                DayOfWeek day = getSchoolDays()[dayValue];
                for (int period = 0; period < NUMBER_OF_PERIODS; period++) {
                    juddTimetable.addPeriod(new TimetablePeriod(
                            getPeriodStartTime(week, day, period),
                            getPeriodEndTime(week, day, period),
                            day,
                            week
                    ));
                }
            }
        }
        return juddTimetable;
    }
}
