package com.futuredyme.Data.Scheduling.Models;

import com.futuredyme.Data.Scheduling.TimeSpanKey;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.Objects;

/**
 * The purpose of TimeSpan is to quantise days to the minimum number of boundaries that exist between periodic events.
 * TimeSpans are STRICTLY non-overlapping.
 * If your days have heterogeneous-seeming subdivisions,
 * where divisions on two different days start at the same time, but end at different times,
 * use a smaller division, and group them using the composed-class "periodic".
 */
@Entity
public class TimeSpan implements Comparable<TimeSpan> {

    @GeneratedValue
    @EmbeddedId
    private TimeSpanKey timeSpanId = new TimeSpanKey();

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @MapsId("startTimeId") // Corresponds to startTimeId in TimeSpanKey
    @JoinColumn(name = "start_time_id")
    private TimeDivision startTime;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @MapsId("endTimeId") // Corresponds to endTimeId in TimeSpanKey
    @JoinColumn(name = "end_time_id")
    private TimeDivision endTime;

    public TimeSpan(LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        this.startTime = TimeDivision.Factory.getTimeDivision(startTime);
        this.endTime = TimeDivision.Factory.getTimeDivision(endTime);
    }

    public TimeSpan() {
    }

    public LocalTime getStartTime() {
        return startTime.getInstant();
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = TimeDivision.Factory.getTimeDivision(startTime);
    }

    public LocalTime getEndTime() {
        return endTime.getInstant();
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = TimeDivision.Factory.getTimeDivision(endTime);
    }

    /**
     * In a TimeSpan, compareTo is only considering the starting time.
     * */
    @Override
    public int compareTo(@NotNull TimeSpan other) {
        if (this.equals(other)) return 0;
        int startTimeComparison = this.startTime.compareTo(other.startTime);
        if (startTimeComparison != 0) return startTimeComparison;
        return this.endTime.compareTo(other.endTime);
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
        TimeSpan timeSpan = (TimeSpan) obj;
        return startTime.equals(timeSpan.startTime) && endTime.equals(timeSpan.endTime);
    }

    public TimeSpanKey getTimeSpanId() {
        return timeSpanId;
    }

    public void setTimeSpanId(TimeSpanKey timeSpanId) {
        this.timeSpanId = timeSpanId;
    }

//    public void setId(Long id) {
//        this.id = id;
//    }
//
//    public Long getId() {
//        return id;
//    }
}
