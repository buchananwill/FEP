package com.futuredyme.Data.Generic.Scheduling.Models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class TimeSpanKey implements Serializable {

    @Column(name = "start_time_id")
    private Long startTimeId;
    @Column(name = "end_time_id")
    private Long endTimeId;

    public TimeSpanKey() {
    }

    public long getStartTimeId() {
        return startTimeId;
    }

    public void setStartTimeId(Long startTimeId) {
        this.startTimeId = startTimeId;
    }

    public long getEndTimeId() {
        return endTimeId;
    }

    public void setEndTimeId(Long endTimeId) {
        this.endTimeId = endTimeId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeSpanKey that)) return false;
        return Objects.equals(startTimeId, that.getStartTimeId()) && Objects.equals(endTimeId, that.getEndTimeId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(startTimeId, endTimeId);
    }
}
