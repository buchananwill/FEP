package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.Calendar.Calendar;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.Collection;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public abstract class Role {
    @Id
    @GeneratedValue
    private Integer id;

    @Column(name = "color_id", length = 6)
    private String colorId;

    @Basic(fetch = FetchType.EAGER)
    private String name = "";
    @Basic
    private LocalDateTime startDate;
    @Basic
    private LocalDateTime thruDate;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "default_calendar_id", unique = true)
    private Calendar defaultCalendar;

    public String getColorId() {
        return colorId;
    }

    public void setColorId(String colorId) {
        this.colorId = colorId;
    }

    public Calendar getDefaultCalendar() {
        return defaultCalendar;
    }

    protected void setDefaultCalendar(Calendar defaultCalendar) {
        this.defaultCalendar = defaultCalendar;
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

    public Integer getId() {
        return id;
    }

    public String getName() {
        return this.name;
    }

    public abstract Party getParty();

    protected Role setName(String name) {
        this.name = name;
        return this;
    }

    protected void setId(Integer id) {
        this.id = id;
    }
}
