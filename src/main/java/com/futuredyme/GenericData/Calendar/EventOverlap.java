package com.futuredyme.GenericData.Calendar;

import java.time.LocalDateTime;
import java.util.Objects;

public class EventOverlap {
    private Integer id;

    private Event precedingEvent;

    private Event overlappingEvent;

    public EventOverlap(Event precedingEvent, Event overlappingEvent) {
        this.precedingEvent = precedingEvent;
        this.overlappingEvent = overlappingEvent;
        this.id = Objects.hash(precedingEvent, overlappingEvent);
    }

    public EventOverlap() {
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EventOverlap that)) return false;
        return Objects.equals(id, that.getId());
    }

    public Integer getId() {
        return id;
    }

    public Event getOverlappingEvent() {
        return overlappingEvent;
    }

    public void setOverlappingEvent(Event overlappingEvent) {
        this.overlappingEvent = overlappingEvent;
    }

    public LocalDateTime getOverlapStart() {
        return overlappingEvent.getEventStart();
    }

    public LocalDateTime getOverlapEnd() {
        return precedingEvent.getEventEnd();
    }

    public Event getPrecedingEvent() {
        return precedingEvent;
    }

    public void setPrecedingEvent(Event precedingEvent) {
        this.precedingEvent = precedingEvent;
    }


}