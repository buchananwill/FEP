package com.futuredyme.Entities.Party;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Party.Graph.PartyNode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.*;


@Entity
@Table(name = "party")
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public abstract class Party implements Nameable, LongIdentifiable {

    public static final String CAMEL_CASE = "party";
    @Id
    @GeneratedValue
    protected Long id;
    private LocalDate dateOfBirth;

    @OneToMany(mappedBy = "party", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PartyNode> partyNodes = new ArrayList<>();
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY)
    private Set<WorkTaskSeriesUnit> workTaskSeriesUnit = new HashSet<>();
    @OneToOne(mappedBy = "organization", cascade = CascadeType.ALL, orphanRemoval = true)
    private WorkSeriesBundleAssignment workSeriesBundleAssignment;
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<ProviderRole> providerRoles = new ArrayList<>();
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<ProviderRoleAvailability> providerRoleAvailability = new ArrayList<>();

    @OneToMany(mappedBy = "party", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProviderRoleTypeWorkTaskTypeSuitability> workTaskTypeProviderRoleTypeSuitabilities = new LinkedHashSet<>();

    public Set<ProviderRoleTypeWorkTaskTypeSuitability> getWorkTaskTypeProviderRoleTypeSuitabilities() {
        return workTaskTypeProviderRoleTypeSuitabilities;
    }

    public void setWorkTaskTypeProviderRoleTypeSuitabilities(Set<ProviderRoleTypeWorkTaskTypeSuitability> workTaskTypeProviderRoleTypeSuitabilities) {
        this.workTaskTypeProviderRoleTypeSuitabilities = workTaskTypeProviderRoleTypeSuitabilities;
    }

    public List<PartyNode> getPartyGraphNodes() {
        return partyNodes;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Party party)) return false;
        return Objects.equals(id, party.getId());
    }

    @Override
    public Long getId() {
        return id;
    }

    public abstract String getPartyType();

    public Collection<WorkTaskSeriesUnit> getWorkTaskSeriesUnits() {
        return workTaskSeriesUnit;
    }

    public WorkSeriesBundleAssignment getWorkSeriesBundleDelivery() {
        return workSeriesBundleAssignment;
    }

    public Collection<ProviderRole> getProviderRoles() {
        return providerRoles;
    }

    public Collection<ProviderRoleAvailability> getProviderAvailabilities() {
        return providerRoleAvailability;
    }

    public void setProviderAvailability(Collection<ProviderRoleAvailability> providerRoleAvailability) {
        this.providerRoleAvailability = providerRoleAvailability;
    }
}
