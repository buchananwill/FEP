package com.futuredyme.Data.Generic.Roles.Party;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Calendar.Calendar;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public abstract class Role implements LongIdentifiable {
    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "color_id", length = 6)
    private String colorId;

    @Basic(fetch = FetchType.EAGER)
    private String name = "";
    @Basic
    private LocalDateTime startDate;
    @Basic
    private LocalDateTime thruDate;

    @OneToMany(mappedBy = "ownerRole", cascade = {CascadeType.MERGE})
    private Collection<Calendar> calendarList = new ArrayList<>();

    public String getColorId() {
        return colorId;
    }

    public void setColorId(String colorId) {
        this.colorId = colorId;
    }

    public abstract Collection<PartyRoleRelationship> getPartyRoleRelationships();

    public LocalDateTime getStartDate() {
        return this.startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getThruDate() {
        return this.thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    protected Role setName(String name) {
        this.name = name;
        return this;
    }

    public abstract Party getParty();

    public Collection<Calendar> getCalendars() {
        return calendarList;
    }


    public Calendar getDefaultCalendar() {
        return getCalendars().stream().findFirst().orElseThrow();
    }
}
