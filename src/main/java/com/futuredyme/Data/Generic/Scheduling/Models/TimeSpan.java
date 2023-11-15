package com.futuredyme.Data.Generic.Scheduling.Models;

import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.Collection;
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

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @MapsId("startTimeId") // Corresponds to startTimeId in TimeSpanKey
    @JoinColumn(name = "start_time_id")
    private TimeDivision startTimeDivision;

    public TimeDivision getStartTimeDivision() {
        return startTimeDivision;
    }

    public TimeDivision getEndTimeDivision() {
        return endTimeDivision;
    }

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @MapsId("endTimeId") // Corresponds to endTimeId in TimeSpanKey
    @JoinColumn(name = "end_time_id")
    private TimeDivision endTimeDivision;
//    public void setId(Long id) {
//        this.id = id;
//    }
//
//    public Long getId() {
//        return id;
//    }
    @OneToMany(mappedBy = "timeSpan", fetch = FetchType.LAZY)
    private Collection<CycleSubspan> cycleSubspans;

    public TimeSpan(LocalTime startTimeDivision, LocalTime endTimeDivision) {
        if (startTimeDivision.isAfter(endTimeDivision)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        this.startTimeDivision = TimeDivision.Factory.getTimeDivision(startTimeDivision);
        this.endTimeDivision = TimeDivision.Factory.getTimeDivision(endTimeDivision);
    }

    public TimeSpan() {
    }

    public LocalTime getStartTime() {
        return startTimeDivision.getInstant();
    }

    public void setStartTime(LocalTime startTime) {
        this.startTimeDivision = TimeDivision.Factory.getTimeDivision(startTime);
    }

    public LocalTime getEndTime() {
        return endTimeDivision.getInstant();
    }

    public void setEndTime(LocalTime endTime) {
        this.endTimeDivision = TimeDivision.Factory.getTimeDivision(endTime);
    }

    /**
     * In a TimeSpan, compareTo is only considering the starting time.
     * */
    @Override
    public int compareTo(@NotNull TimeSpan other) {
        if (this.equals(other)) return 0;
        int startTimeComparison = this.startTimeDivision.compareTo(other.getStartTimeDivision());
        if (startTimeComparison != 0) return startTimeComparison;
        return this.endTimeDivision.compareTo(other.getEndTimeDivision());
    }

    @Override
    public int hashCode() {
        return Objects.hash(startTimeDivision, endTimeDivision);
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
        return this.startTimeDivision.equals(timeSpan.getStartTimeDivision()) && endTimeDivision.equals(timeSpan.getEndTimeDivision());
    }

    public TimeSpanKey getTimeSpanId() {
        return timeSpanId;
    }

    public void setTimeSpanId(TimeSpanKey timeSpanId) {
        this.timeSpanId = timeSpanId;
    }

    public Collection<CycleSubspan> getCycleSubspans() {
        return cycleSubspans;
    }

    public void setCycleSubspans(Collection<CycleSubspan> cycleSubspan) {
        this.cycleSubspans = cycleSubspan;
    }
}
