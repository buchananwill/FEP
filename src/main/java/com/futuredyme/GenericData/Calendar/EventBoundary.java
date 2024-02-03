package com.futuredyme.GenericData.Calendar;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "EventBoundary", uniqueConstraints = {
        @UniqueConstraint(name = "uc_eventboundary_position", columnNames = {"position", "schedule_event_id"})
})
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "position", discriminatorType = DiscriminatorType.CHAR)
@DiscriminatorValue(value = "A")
@Audited
public abstract class EventBoundary {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "schedule_event_id", nullable = false)
    private Event event;

    @Column(name = "instant", nullable = false)
    private LocalDateTime instant;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Event getScheduleEvent() {
        return event;
    }

    protected EventBoundary() {
    }

    public EventBoundary(Event event, LocalDateTime instant) {
        this.id = UUID.randomUUID();
        this.event = event;
        setInstant(instant);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EventBoundary that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public abstract boolean isStart();



    public LocalDateTime getInstant() {
        return instant;
    }

    protected void setInstant(LocalDateTime instant) {
        this.instant = instant;
    }
}