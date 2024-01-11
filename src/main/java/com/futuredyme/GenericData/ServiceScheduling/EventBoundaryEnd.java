package com.futuredyme.GenericData.ServiceScheduling;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("E")
public class EventBoundaryEnd extends EventBoundary {
    protected EventBoundaryEnd() {
    }

    public EventBoundaryEnd(ScheduleEvent scheduleEvent, LocalDateTime instant) {
        super(scheduleEvent, instant);
    }

    @Override
    public boolean isStart() {
        return false;
    }
}