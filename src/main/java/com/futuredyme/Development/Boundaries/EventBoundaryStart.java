package com.futuredyme.Development.Boundaries;

import com.futuredyme.GenericData.Calendar.Event;

import java.time.LocalDateTime;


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