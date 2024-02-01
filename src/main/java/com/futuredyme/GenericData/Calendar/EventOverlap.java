package com.futuredyme.GenericData.Calendar;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "event_overlap")
public class EventOverlap {
    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE},optional = false)
    @JoinColumn(name = "preceding_event_id", nullable = false)
    private Event precedingEvent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "overlapping_event_id", nullable = false)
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

    public EventBoundaryStart getOverlapStart() {
        return overlappingEvent.getEventBoundaryStart();
    }

    public EventBoundaryEnd getOverlapEnd() {
        return precedingEvent.getEventBoundaryEnd();
    }

    public Event getPrecedingEvent() {
        return precedingEvent;
    }

    public void setPrecedingEvent(Event precedingEvent) {
        this.precedingEvent = precedingEvent;
    }


}