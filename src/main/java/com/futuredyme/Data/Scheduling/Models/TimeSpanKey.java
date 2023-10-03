package com.futuredyme.Data.Scheduling.Models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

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
}
