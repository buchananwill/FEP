package com.futuredyme.GenericData.Calendar;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("E")
public class EventBoundaryEnd extends EventBoundary {
    protected EventBoundaryEnd() {
    }

    public EventBoundaryEnd(Event event, LocalDateTime instant) {
        super(event, instant);
    }

    @Override
    public boolean isStart() {
        return false;
    }
}