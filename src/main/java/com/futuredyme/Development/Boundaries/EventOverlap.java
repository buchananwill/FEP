package com.futuredyme.Development.Boundaries;

import com.futuredyme.GenericData.Calendar.Event;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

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

    public LocalDateTime getOverlapStart() {
        return overlappingEvent.getStart();
    }

    public LocalDateTime getOverlapEnd() {
        return precedingEvent.getEnd();
    }

    public Event getPrecedingEvent() {
        return precedingEvent;
    }

    public void setPrecedingEvent(Event precedingEvent) {
        this.precedingEvent = precedingEvent;
    }

    private Set<EventOverlap> computeOverlaps(List<Event> events) {
        Comparator<EventBoundary> eventBoundaryComparator = (boundary1, boundary2) -> {
            // Equality case
            if (boundary1.equals(boundary2)) return 0;

            boolean boundary1isStart = boundary1.isStart();
            boolean boundary2isStart = boundary2.isStart();

            // Same event case
            if (boundary1.getScheduleEvent().equals(boundary2.getScheduleEvent())) {
                return boundary1isStart ? - 1 : 1;
            }

            LocalDateTime instant1 = boundary1.getInstant();
            LocalDateTime instant2 = boundary2.getInstant();

            // General case of earlier boundary comes first.
            if (!instant1.equals(instant2)) {
                return instant1.compareTo(instant2);
            }

            // Tie break with the event that was created first if they exactly overlap.
            if (boundary1isStart==boundary2isStart) {
                return boundary1.getScheduleEvent().getCreationTime().compareTo(boundary2.getScheduleEvent().getCreationTime());
            }

            // Otherwise return the boundary which is an end, so events can exactly abut.
            return boundary2isStart ? -1 : 1;
        };
        List<EventBoundary> eventBoundaryList = new ArrayList<>();
        events.stream().map(Event::getEventBoundaries).forEach(eventBoundaryList::addAll);
        eventBoundaryList.sort(eventBoundaryComparator);
        Set<Event> activeEvents = new HashSet<>();
        Set<EventOverlap> overlaps = new HashSet<>();

        for (EventBoundary eventBoundary : eventBoundaryList) {
            if (!eventBoundary.isStart())
                activeEvents.remove(eventBoundary.getScheduleEvent());
            if (activeEvents.size() > 1) {
                Event overlappingEvent = eventBoundary.getScheduleEvent();
                for (Event activeEvent : activeEvents) {
                    overlaps.add(new EventOverlap(activeEvent, overlappingEvent));
                }
            }
            activeEvents.add(eventBoundary.getScheduleEvent());
        }
        return overlaps;
    }


}