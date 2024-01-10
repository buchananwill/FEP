package com.futuredyme.DomainData.WorkshopScheduling.Entities;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "schedule_event_attendance", uniqueConstraints = {
        @UniqueConstraint(name = "uc_scheduleeventattendance", columnNames = {"party_id", "schedule_event_id"})
})

public class ScheduleEventAttendance {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "schedule_event_id", nullable = false)
    private ScheduleEvent scheduleEvent;

    public ScheduleEventAttendance(ScheduleEvent scheduleEvent, Party party) {
        this.scheduleEvent = scheduleEvent;
        this.party = party;
        scheduleEvent.getScheduleEventAttendances().add(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ScheduleEventAttendance that = (ScheduleEventAttendance) o;
        return Objects.equals(party, that.getParty()) && Objects.equals(scheduleEvent, that.getScheduleEvent());
    }

    @Override
    public int hashCode() {
        return Objects.hash(party, scheduleEvent);
    }

    public ScheduleEventAttendance() {
    }

    public ScheduleEvent getScheduleEvent() {
        return scheduleEvent;
    }

    public void setScheduleEvent(ScheduleEvent scheduleEvent) {
        this.scheduleEvent = scheduleEvent;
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