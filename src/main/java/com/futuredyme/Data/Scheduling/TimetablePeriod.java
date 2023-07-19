package com.futuredyme.Data.Scheduling;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

public class TimetablePeriod implements Comparable<TimetablePeriod> {

    private final Period period;
    private final DayOfWeek dayOfWeek;
    private final int zeroIndexedWeekNumber;

    public TimetablePeriod(LocalTime startTime, LocalTime endTime, DayOfWeek dayOfWeek, int zeroIndexedWeekNumber) {
        this.period = new Period(startTime, endTime);
        this.dayOfWeek = dayOfWeek;
        this.zeroIndexedWeekNumber = zeroIndexedWeekNumber;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public int getZeroIndexedWeekNumber() {
        return zeroIndexedWeekNumber;
    }

    public boolean isBefore(TimetablePeriod other) {
        if (this.cycleDay() < other.cycleDay()) return true;
        else if (this.cycleDay() > other.cycleDay()) return false;
        else return this.period.isBefore(other.period);
    }


    public boolean isAfter(TimetablePeriod other) {
        return (other.isBefore(this));
    }

    @Override
    public int compareTo(TimetablePeriod other) {
        if (isBefore(other)) return -1;
        if (this.equals(other)) return 0;
        return 1;
    }

    public LocalTime getStartTime() {
        return period.getStartTime();
    }

    public  LocalTime getEndTime() {
        return period.getEndTime();
    }

    @Override
    public String toString() {
        return "Week " + zeroIndexedWeekNumber + " " + dayOfWeek + ": " + getStartTime() + "-" + getEndTime();
    }

    public Duration getDuration() {
        return Duration.between(period.getStartTime(), period.getEndTime());
    }

    public int cycleDay() {
        return dayOfWeek.getValue() + zeroIndexedWeekNumber * 7; // (Days in the week)
    }

    @Override
    public int hashCode() {
        return Objects.hash(period, cycleDay());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        TimetablePeriod other = (TimetablePeriod) obj;
        return Objects.equals(period, other.period) &&
                Objects.equals(cycleDay(), other.cycleDay());
    }

}
