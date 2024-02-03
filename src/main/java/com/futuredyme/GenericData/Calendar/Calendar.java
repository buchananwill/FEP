package com.futuredyme.GenericData.Calendar;

import com.futuredyme.GenericData.PhysicalEntities.Roles.Role;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "calendar")
@Audited
public class Calendar {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "owner_role_id", nullable = false)
    private Role ownerRole;

    @OneToMany(mappedBy = "calendar", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Event> events = new LinkedHashSet<>();


    protected Calendar() {
    }

    public Calendar(Role role) {
        this.id = UUID.randomUUID();
        this.ownerRole = role;
    }

    public Set<Event> getScheduleEvents() {
        return events;
    }

    public void setScheduleEvents(Set<Event> events) {
        this.events = events;
    }

    public Role getOwnerRole() {
        return ownerRole;
    }

    public void setOwnerRole(Role ownerRole) {
        this.ownerRole = ownerRole;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

}