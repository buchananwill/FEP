package com.futuredyme.Development.Boundaries;

import com.futuredyme.GenericData.Calendar.Event;

import java.time.LocalDateTime;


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