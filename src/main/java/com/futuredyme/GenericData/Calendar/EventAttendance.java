package com.futuredyme.GenericData.Calendar;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Objects;

@Entity
@Table(name = "schedule_event_attendance", uniqueConstraints = {
        @UniqueConstraint(name = "uc_scheduleeventattendance", columnNames = {"party_id", "schedule_event_id"})
})
@Audited
public class EventAttendance {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "schedule_event_id", nullable = false)
    private Event event;

    public EventAttendance(Event event, Party party) {
        this.event = event;
        this.party = party;
        event.getScheduleEventAttendances().add(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EventAttendance that = (EventAttendance) o;
        return Objects.equals(party, that.getParty()) && Objects.equals(event, that.getScheduleEvent());
    }

    @Override
    public int hashCode() {
        return Objects.hash(party, event);
    }

    public EventAttendance() {
    }

    public Event getScheduleEvent() {
        return event;
    }

    public void setScheduleEvent(Event event) {
        this.event = event;
    }

    public Party getParty() {
        return party;
    }

    public void setParty(Party party) {
        this.party = party;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}