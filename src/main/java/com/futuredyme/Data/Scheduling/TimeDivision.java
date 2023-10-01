package com.futuredyme.Data.Scheduling;

import jakarta.persistence.Basic;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.Objects;

/**
 * The purpose of TimeDivision is to quantise days to the minimum number of boundaries that exist between periodic events.
 * TimeDivisions are STRICTLY non-overlapping.
 * If your days have heterogeneous-seeming subdivisions,
 * where divisions on two different days start at the same time, but end at different times,
 * use a smaller division, and group them using the composed-class "periodic".
 */
@Entity
public class TimeDivision implements Comparable<TimeDivision> {


    @Id @NotNull
    private LocalTime startTime;
    @Basic @NotNull
    private LocalTime endTime;
//    @Id @GeneratedValue
//    private Long id;

    public TimeDivision(LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public TimeDivision() {
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    @Override
    public int compareTo(TimeDivision other) {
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
        TimeDivision timeDivision = (TimeDivision) obj;
        return startTime.equals(timeDivision.startTime) && endTime.equals(timeDivision.endTime);
    }

//    public void setId(Long id) {
//        this.id = id;
//    }
//
//    public Long getId() {
//        return id;
//    }
}
