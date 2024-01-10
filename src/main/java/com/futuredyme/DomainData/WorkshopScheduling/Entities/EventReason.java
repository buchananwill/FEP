package com.futuredyme.DomainData.WorkshopScheduling.Entities;

import com.futuredyme.DomainData.WorkshopScheduling.Entities.ScheduleEvent;
import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "event_reason")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "reason", discriminatorType = DiscriminatorType.CHAR)
@DiscriminatorValue("A")
public abstract class EventReason {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    protected Long id;

    @OneToMany(mappedBy = "eventReason", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ScheduleEvent> scheduleEvents = new LinkedHashSet<>();

    public Set<ScheduleEvent> getScheduleEvents() {
        return scheduleEvents;
    }

    public void setScheduleEvents(Set<ScheduleEvent> scheduleEvents) {
        this.scheduleEvents = scheduleEvents;
    }

    public Long getId() {
        return id;
    }
}
