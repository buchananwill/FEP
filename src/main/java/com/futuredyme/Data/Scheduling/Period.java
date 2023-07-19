package com.futuredyme.Data.Scheduling;

import java.time.LocalTime;
import java.util.Objects;

public class Period implements Comparable<Period> {

    private final LocalTime startTime;
    private final LocalTime endTime;

    public Period(LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public boolean isBefore(Period other) {
        if (endTime.equals(other.getStartTime())) return true;
        if (startTime.equals(other.getStartTime())) return endTime.isBefore(other.getEndTime());
        return this.startTime.isBefore(other.startTime);
    }

    public boolean isAfter(Period other) {
        return this.startTime.isAfter(other.endTime);
    }

    @Override
    public int compareTo(Period other) {
        return this.startTime.compareTo(other.startTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startTime, endTime);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Period period = (Period) obj;
        return startTime.equals(period.startTime) && endTime.equals(period.endTime);
    }

}
