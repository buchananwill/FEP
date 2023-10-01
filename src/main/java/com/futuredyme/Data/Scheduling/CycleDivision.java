package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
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
public class CycleDivision implements Worker<CycleFactory> {

    @Id
    @GeneratedValue
    private long id; // persistence ID
    @ManyToOne (cascade = {CascadeType.PERSIST, CascadeType.REMOVE, CascadeType.REFRESH})
    @NotNull
    private TimeDivision timeDivision;

    // TODO replace this with a reference back to the cycle for the starting day of the cycle.
    private int zeroIndexedWeekNumber;
    @Basic
    @NotNull
    private int zeroIndexedCycleDay;

    public CycleDivision(TimeDivision timeDivision, DayOfWeek dayOfWeek, int zeroIndexedWeekNumber) {
        this.timeDivision = timeDivision;
        this.zeroIndexedWeekNumber = zeroIndexedWeekNumber;
        zeroIndexedCycleDay = (dayOfWeek.getValue() - Constants.ZERO_INDEX_OFFSET) + zeroIndexedWeekNumber * 7;
    }

    public CycleDivision() {
    }

    public int getZeroIndexedWeekNumber() {
        return zeroIndexedWeekNumber;
    }

    @Override
    public int compareTo(@NotNull @org.jetbrains.annotations.NotNull Worker<CycleFactory> other) {
        if (isBefore(other)) return -1;
        if (this.equals(other)) return 0;
        return 1;
    }

    public boolean isBefore(Worker<CycleFactory> other) {
        if (other instanceof CycleDivision otherCycleDivision) {
            if (this.getZeroIndexedCycleDay() < otherCycleDivision.getZeroIndexedCycleDay()) return true;
            else if (this.getZeroIndexedCycleDay() > otherCycleDivision.getZeroIndexedCycleDay()) return false;
            else return this.timeDivision.compareTo(otherCycleDivision.timeDivision) < 0;
        }
        return false;
    }

    public int getZeroIndexedCycleDay() {
        return zeroIndexedCycleDay; // (Days in the week)
    }

    public Duration getDuration() {
        return Duration.between(timeDivision.getStartTime(), timeDivision.getEndTime());
    }

    @Override
    public int hashCode() {
        return Objects.hash(timeDivision, zeroIndexedCycleDay);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        CycleDivision other = (CycleDivision) obj;
        return Objects.equals(timeDivision, other.timeDivision) && getZeroIndexedCycleDay() == other.getZeroIndexedCycleDay();
    }

    @Override
    public String toString() {
        return "Week " + zeroIndexedWeekNumber + " " + getDayOfWeek() + ": " + getStartTime() + "-" + getEndTime();
    }

    public DayOfWeek getDayOfWeek() {
        return DayOfWeek.of((zeroIndexedCycleDay + Constants.ZERO_INDEX_OFFSET) % 7);
    }

    public LocalTime getStartTime() {
        return timeDivision.getStartTime();
    }

    public LocalTime getEndTime() {
        return timeDivision.getEndTime();
    }

    @Override
    public TaskCost calculateBaseCost(TaskRequest<CycleFactory> taskRequest) {
        CycleFactory cycleFactory = (CycleFactory) taskRequest.getTaskSource();
        double cost = cycleFactory.offerFee(new LessonTime(this));
        return new TaskCost(cost);
    }
}
