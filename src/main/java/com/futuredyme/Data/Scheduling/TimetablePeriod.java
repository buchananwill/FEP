package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskOffering;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

public class TimetablePeriod implements Worker<CycleFactory> {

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

    public boolean isBefore(Worker<CycleFactory> other) {
        if (other instanceof TimetablePeriod otherTimetablePeriod) {
            if (this.getZeroIndexedCycleDay() < otherTimetablePeriod.getZeroIndexedCycleDay()) return true;
            else if (this.getZeroIndexedCycleDay() > otherTimetablePeriod.getZeroIndexedCycleDay()) return false;
            else return this.period.isBefore(otherTimetablePeriod.period);
        }
        return false;
    }

    @Override
    public int compareTo(@NotNull Worker<CycleFactory> other) {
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

    public int getZeroIndexedCycleDay() {
        return (dayOfWeek.getValue() - Constants.ZERO_INDEX_OFFSET) + zeroIndexedWeekNumber * 7; // (Days in the week)
    }

    @Override
    public int hashCode() {
        return Objects.hash(period, getZeroIndexedCycleDay());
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
                Objects.equals(getZeroIndexedCycleDay(), other.getZeroIndexedCycleDay());
    }

    @Override
    public TaskCost calculateBaseCost(TaskOffering<CycleFactory> taskOffering) {
        CycleFactory cycleFactory = (CycleFactory) taskOffering.getTaskSource();
        double cost = cycleFactory.offerFee(new LessonTime(this));
        return new TaskCost(cost);
    }
}
