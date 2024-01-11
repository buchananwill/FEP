package com.futuredyme.GenericData.ServiceScheduling;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("S")
public class EventBoundaryStart extends EventBoundary {

    @Override
    public boolean isStart() {
        return true;
    }

    protected EventBoundaryStart() {
        super();
    }

    public EventBoundaryStart(ScheduleEvent scheduleEvent, LocalDateTime instant) {
        super(scheduleEvent, instant);
    }
}