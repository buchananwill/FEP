package com.futuredyme.GenericData.Calendar;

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

    /**
     * <h4>Must return values as follows:</h4>
     * <ul>
     *      <li><strong>1:</strong> success</li>
     *      <li><strong>0:</strong> not yet validated</li>
     *      <li><strong>-1:</strong> failure</li>
     * </ul>
     * */
    public abstract Float getNormalisedOutcomeMeasure();
}
