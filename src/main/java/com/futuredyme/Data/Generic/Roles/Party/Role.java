package com.futuredyme.Data.Generic.Roles.Party;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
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
public abstract class Role implements LongIdentifiable, Nameable {
    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "color_code", length = 6)
    private String colorCode;

    @Basic(fetch = FetchType.EAGER)
    private String name = "";
    @Basic
    private LocalDateTime startDate;
    @Basic
    private LocalDateTime thruDate;

    @OneToMany(mappedBy = "ownerRole", cascade = {CascadeType.MERGE})
    private Collection<Calendar> calendarList = new ArrayList<>();

    public String getColorCode() {
        return colorCode;
    }

    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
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

    public void setName(String name) {
        this.name = name;
    }

    public abstract Party getParty();

    public Collection<Calendar> getCalendars() {
        return calendarList;
    }


    public Calendar getDefaultCalendar() {
        return getCalendars().stream().findFirst().orElseThrow();
    }
}
