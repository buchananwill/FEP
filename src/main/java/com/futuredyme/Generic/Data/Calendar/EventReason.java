package com.futuredyme.Generic.Data.Calendar;



import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "event_reason")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "reason", discriminatorType = DiscriminatorType.CHAR)
@DiscriminatorValue("A")
@Audited
public abstract class EventReason {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    protected Long id;

    @OneToMany(mappedBy = "eventReason", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Event> events = new LinkedHashSet<>();

    public Set<Event> getEvents() {
        return events;
    }

    public void setScheduleEvents(Set<Event> events) {
        this.events = events;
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
