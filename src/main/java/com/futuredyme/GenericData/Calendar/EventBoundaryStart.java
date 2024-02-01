package com.futuredyme.GenericData.Calendar;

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

    public EventBoundaryStart(Event event, LocalDateTime instant) {
        super(event, instant);
    }
}