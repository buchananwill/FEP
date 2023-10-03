package com.futuredyme.Data.Scheduling.Models;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Scheduling.Constants;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

@Entity
public class CycleTimeSpan implements Worker<CycleFactory> {

    @Id
    @GeneratedValue
    private long id; // persistence ID
    @ManyToOne (cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @NotNull
    private TimeSpan timeSpan;

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    private String description;

    // TODO replace this with a reference back to the cycle for the starting day of the cycle.
    private int zeroIndexedWeekNumber;
    @Basic
    @NotNull
    private int zeroIndexedCycleDay;

    public CycleTimeSpan(TimeSpan timeSpan, int zeroIndexedDayNumber) {
        this.timeSpan = timeSpan;
        this.zeroIndexedWeekNumber = zeroIndexedDayNumber;
        zeroIndexedCycleDay = zeroIndexedDayNumber;
        this.setDescription("Period");
    }

    public CycleTimeSpan() {
    }

    public int getZeroIndexedWeekNumber() {
        return zeroIndexedCycleDay / DayOfWeek.values().length;
    }

    @Override
    public int compareTo(@NotNull @org.jetbrains.annotations.NotNull Worker<CycleFactory> other) {
        if (this.equals(other)) return 0;
        if (other instanceof CycleTimeSpan otherCycleTimeSpan) {
            if (this.getZeroIndexedCycleDay() != otherCycleTimeSpan.getZeroIndexedCycleDay())
                return this.getZeroIndexedCycleDay() - otherCycleTimeSpan.getZeroIndexedCycleDay();
            else return this.timeSpan.compareTo(otherCycleTimeSpan.timeSpan);
        }
        else throw new IllegalArgumentException("Comparisons to other Worker implementations not supported.");
    }

    public int getZeroIndexedCycleDay() {
        return zeroIndexedCycleDay; // (Days in the week)
    }

    public Duration getDuration() {
        return Duration.between(timeSpan.getStartTime(), timeSpan.getEndTime());
    }

    @Override
    public int hashCode() {
        return Objects.hash(timeSpan, zeroIndexedCycleDay);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        CycleTimeSpan other = (CycleTimeSpan) obj;
        return Objects.equals(timeSpan, other.timeSpan) && getZeroIndexedCycleDay() == other.getZeroIndexedCycleDay();
    }

    @Override
    public String toString() {
        return "Week " + getZeroIndexedWeekNumber() + " " + getDayOfWeek() + ": " + getStartTime() + "-" + getEndTime();
    }

    public DayOfWeek getDayOfWeek() {
        return DayOfWeek.of((zeroIndexedCycleDay + Constants.ZERO_INDEX_OFFSET) % 7);
    }

    public LocalTime getStartTime() {
        return timeSpan.getStartTime();
    }

    public LocalTime getEndTime() {
        return timeSpan.getEndTime();
    }

    @Override
    public TaskCost calculateBaseCost(TaskRequest<CycleFactory> taskRequest) {
        CycleFactory cycleFactory = (CycleFactory) taskRequest.getTaskSource();
        double cost = cycleFactory.offerFee(new CombinedCycleTimeSpan(this));
        return new TaskCost(cost);
    }
}
