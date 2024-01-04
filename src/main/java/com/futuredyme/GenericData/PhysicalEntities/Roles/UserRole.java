package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.Scheduling.EntityGraphNames;
import com.futuredyme.GenericData.Services.ServiceCategory;

import jakarta.persistence.*;


import java.time.LocalDateTime;
import java.util.*;


@NamedEntityGraph(
        name = EntityGraphNames.USER_PARTY_ROLE,
        attributeNodes = {
                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph"),
                @NamedAttributeNode(value = "party", subgraph = "party.subgraph"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceCategory.subgraph",
                        type = ServiceCategory.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                        }
                ),
                @NamedSubgraph(
                        name = "party.subgraph",
                        type = Party.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }

                )
        }
)
@Entity
@Table(name = "user_party_role")
public class UserRole implements PartyRole<UserRole> {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_category_id", nullable = false)
    private ServiceCategory serviceCategory;
    @OneToMany(mappedBy = "toPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();
    @OneToMany(mappedBy = "userRole", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceRequirement> serviceRequirements = new LinkedHashSet<>();

    @Id
    @GeneratedValue
    private Integer id;
    @Basic(fetch = FetchType.EAGER)
    private String name = "";
    @Basic
    private LocalDateTime startDate;
    @Basic
    private LocalDateTime thruDate;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private Party party;
    public UserRole(ServiceCategory serviceCategory, Party party) {
        setServiceCategory(serviceCategory);
        setParty(party);
        setStartDate(LocalDateTime.now());

    }

    protected UserRole() {
    }

    @Override
    public UserRole getRoleType() {
        return this;
    }

    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationships;
    }

    public void setPartyRoleRelationships(Collection<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
    }

    public Set<ServiceRequirement> getServiceRequirements() {
        return serviceRequirements;
    }

    protected UserRole setServiceRequirements(Set<ServiceRequirement> serviceRequirements) {
        this.serviceRequirements = serviceRequirements;
        return this;
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceCategory, getParty(), getStartDate());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserRole that)) return false;
        return Objects.equals(serviceCategory, that.getServiceCategory()) && Objects.equals(getParty(), that.getParty()) && Objects.equals(getStartDate(), that.getStartDate());
    }

    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    protected UserRole setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
        return this;
    }

    public Integer getId() {
        return id;
    }

    protected UserRole setParty(Party partyAssignedToRole) {
        this.party = partyAssignedToRole;
        return this;
    }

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

    public String getName() {
        return this.name;
    }

    public UserRole setName(String name) {
        this.name = name;
        return this;
    }

    public Party getParty() {
        return this.party;
    }
}
