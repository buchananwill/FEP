package com.futuredyme.Data.Generic.Scheduling.Models;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

@Entity
public class CycleSubSpan implements Worker<CycleFactory> {

    @Id
    @GeneratedValue
    private long id; // persistence ID
    @ManyToOne (cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @NotNull
    private TimeSpan timeSpan;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_id")
    private Cycle parentCycle;
    private String description;
    @Basic
    @NotNull
    private int zeroIndexedCycleDay;

    public CycleSubSpan(TimeSpan timeSpan, int zeroIndexedDayNumber) {
        this.timeSpan = timeSpan;
        zeroIndexedCycleDay = zeroIndexedDayNumber;
        this.setDescription("Period");
    }

    public CycleSubSpan() {
    }

    public Cycle getParentCycle() {
        return parentCycle;
    }

    public void setParentCycle(Cycle parentCycle) {
        this.parentCycle = parentCycle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public int compareTo(@NotNull @org.jetbrains.annotations.NotNull Worker<CycleFactory> other) {
        if (this.equals(other)) return 0;
        if (other instanceof CycleSubSpan otherCycleSubSpan) {
            if (this.getZeroIndexedCycleDay() != otherCycleSubSpan.getZeroIndexedCycleDay())
                return this.getZeroIndexedCycleDay() - otherCycleSubSpan.getZeroIndexedCycleDay();
            else return this.timeSpan.compareTo(otherCycleSubSpan.timeSpan);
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
        CycleSubSpan other = (CycleSubSpan) obj;
        return Objects.equals(timeSpan, other.timeSpan) && getZeroIndexedCycleDay() == other.getZeroIndexedCycleDay();
    }

    @Override
    public String toString() {
        return "Week " + getZeroIndexedWeekNumber() + " " + getDayOfWeek() + ": " + getStartTime() + "-" + getEndTime();
    }

    public int getZeroIndexedWeekNumber() {
        return zeroIndexedCycleDay / DayOfWeek.values().length;
    }

    public DayOfWeek getDayOfWeek() {
        int valueOfCycleStartDay = parentCycle.getCycleDayZero().getValue();
        return DayOfWeek.of((zeroIndexedCycleDay + valueOfCycleStartDay) % 7);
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
        double cost = cycleFactory.offerFee(new CombinedCycleSubSpan(this));
        return new TaskCost(cost);
    }
}
