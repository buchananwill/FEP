package com.futuredyme.Development.Overlaps;

import com.futuredyme.Data.Generic.Calendar.Event;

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