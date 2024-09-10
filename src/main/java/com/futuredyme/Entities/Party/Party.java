package com.futuredyme.Entities.Party;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Party.Graph.PartyNode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;


@Entity
@Table(name = "party")
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public abstract class Party implements Nameable, LongIdentifiable {

    public static final String CAMEL_CASE = "party";
    @Id
    @GeneratedValue
    protected Long id;

    @Column
    private LocalDate dateOfBirth;

    @OneToMany(mappedBy = "party", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PartyNode> partyNodes = new ArrayList<>();
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY)
    private Set<WorkTaskSeriesUnit> workTaskSeriesUnit = new HashSet<>();

    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<ProviderRole> providerRoles = new ArrayList<>();

    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<ProviderRoleAvailability> providerRoleAvailability = new ArrayList<>();

    @OneToMany(mappedBy = "party", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<ProviderRoleTypeWorkTaskTypeSuitability> workTaskTypeProviderRoleTypeSuitabilities = new ArrayList<>();

    public List<ProviderRoleAvailability> getProviderRoleAvailabilities(Predicate<ProviderRoleAvailability> providerRoleTypePredicate) {
        return getProviderRoleAvailabilities()
                .stream()
                .filter(providerRoleTypePredicate)
                .toList();
    }

    public List<ProviderRoleAvailability> getProviderRoleAvailabilities(ProviderRoleType providerRoleType) {
        Predicate<ProviderRoleAvailability> predicate = ProviderRoleAvailability.getProviderRoleTypePredicate(providerRoleType);
        return getProviderRoleAvailabilities(predicate);
    }

    public List<ProviderRoleTypeWorkTaskTypeSuitability> getWorkTaskTypeProviderRoleTypeSuitabilities() {
        return workTaskTypeProviderRoleTypeSuitabilities;
    }

    protected void setWorkTaskTypeProviderRoleTypeSuitabilities(List<ProviderRoleTypeWorkTaskTypeSuitability> workTaskTypeProviderRoleTypeSuitabilities) {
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



    public Collection<ProviderRole> getProviderRoles() {
        return providerRoles;
    }

    public Collection<ProviderRoleAvailability> getProviderRoleAvailabilities() {
        return providerRoleAvailability;
    }

    public Optional<ProviderRole> getProviderRole(ProviderRoleType providerRoleType) {
        return getProviderRoles().stream()
                .filter(pr -> pr.getType().equals(providerRoleType))
                .findFirst();
    }

    /**
     * TODO: This is currently assuming that we could make a party available for any of its roles at any time it is available for any role, i.e role availability can be re-allocated within the roles of any single party.
     * */
    public boolean isAvailable(Set<CycleSubspan> cycleSubspans) {
        return providerRoleAvailability.stream().map(ProviderRoleAvailability::getCycleSubspan).collect(Collectors.toSet()).containsAll(cycleSubspans);
    }
}
