package com.futuredyme.Entities.Party;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Party.Graph.PartyNode;
import com.futuredyme.Entities.Roles.Party.Provider.*;
import com.futuredyme.Entities.Roles.ResourceWithAvailability;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.ui.Color;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;


@Entity
@Table(name = "party")
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public abstract class Party implements Nameable, LongIdentifiable, ResourceWithAvailability<ProviderRole> {
    public static final String CAMEL_CASE = "party";
    @Id
    @GeneratedValue
    protected Long id;
    @Setter
    @Getter
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;
    @Setter
    @Getter
    @Column
    private LocalDate dateOfBirth;

    @OneToMany(mappedBy = "party", orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PartyNode> partyNodes = new ArrayList<>();

    @Getter
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<ProviderRole> providerRoles = new ArrayList<>();

    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<ProviderRoleAvailability> providerRoleAvailability = new ArrayList<>();

    @Getter
    @OneToMany(mappedBy = "party", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<ProviderRoleTypeWorkTaskTypeSuitability> workTaskTypeProviderRoleTypeSuitabilities = new ArrayList<>();

    public List<ProviderRoleAvailability> getProviderRoleAvailabilities(ProviderRoleType providerRoleType) {
        Predicate<ProviderRoleAvailability> predicate = ProviderRoleAvailability.getProviderRoleTypePredicate(providerRoleType);
        return getProviderRoleAvailabilities(predicate);
    }

    public List<ProviderRoleAvailability> getProviderRoleAvailabilities(Predicate<ProviderRoleAvailability> providerRoleTypePredicate) {
        return getProviderRoleAvailabilities()
                .stream()
                .filter(providerRoleTypePredicate)
                .toList();
    }

    public Collection<ProviderRoleAvailability> getProviderRoleAvailabilities() {
        return providerRoleAvailability;
    }

    @Override
    public List<RoleAvailability<ProviderRole>> getRoleAvailabilities() {
        return new ArrayList<>(providerRoleAvailability);
    }

    @Override
    public List<RoleAvailability<ProviderRole>> getRoleAvailabilities(ResourceRequirementItemWithClassification<ProviderRole> requirementItemWithClassification) {
        Long resourceRoleTypeId = requirementItemWithClassification.getResourceRoleTypeId();
        List<ProviderRoleAvailability> list = getProviderRoleAvailabilities()
                .stream()
                .filter(pra -> pra.getProviderRole().getType().getId().equals(resourceRoleTypeId))
                .toList();
        return new ArrayList<>(list);
    }

    protected void setWorkTaskTypeProviderRoleTypeSuitabilities(List<ProviderRoleTypeWorkTaskTypeSuitability> workTaskTypeProviderRoleTypeSuitabilities) {
        this.workTaskTypeProviderRoleTypeSuitabilities = workTaskTypeProviderRoleTypeSuitabilities;
    }

    public List<PartyNode> getPartyGraphNodes() {
        return partyNodes;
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

    public abstract PartyType getPartyType();

    public Optional<ProviderRole> getProviderRole(ProviderRoleType providerRoleType) {
        return getProviderRoles().stream()
                .filter(pr -> pr.getType().equals(providerRoleType))
                .findFirst();
    }

    /**
     * TODO: This is currently assuming that we could make a party available for any of its roles at any time it is available for any role, i.e role availability can be re-allocated within the roles of any single party.
     * */
    public boolean isAvailable(Set<CycleSubspan> cycleSubspans) {
        return providerRoleAvailability.stream().map(ProviderRoleAvailability::getCycleSubspanId).collect(Collectors.toSet()).containsAll(cycleSubspans);
    }

    public String getNameDateOfBirthString() {
        return getName() + getDateOfBirth().toString();
    }
}
