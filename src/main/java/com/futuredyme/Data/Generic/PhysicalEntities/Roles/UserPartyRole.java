package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.Services.ServiceCategory;

import jakarta.persistence.*;


import java.time.LocalDateTime;
import java.util.*;


@NamedEntityGraph(
        name = EntityGraphNames.USER_PARTY_ROLE,
        attributeNodes = {
                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph"),
                @NamedAttributeNode(value = "partyAssignedToRole", subgraph = "partyAssignedToRole.subgraph"),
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
                        name = "partyAssignedToRole.subgraph",
                        type = Party.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }

                )
        }
)
@Entity
@Table(name = "user_party_role")
public class UserPartyRole extends ServicePartyRole {


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_category_id", nullable = false)
    private ServiceCategory serviceCategory;
    @OneToMany(mappedBy = "toPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();
    @OneToMany(mappedBy = "userPartyRole", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceRequirement> serviceRequirements = new LinkedHashSet<>();
    public UserPartyRole(ServiceCategory serviceCategory, Party partyAssignedToRole) {
        setServiceCategory(serviceCategory);
        setPartyAssignedToRole(partyAssignedToRole);
        setStartDate(LocalDateTime.now());

    }

    protected UserPartyRole() {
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

    protected UserPartyRole setServiceRequirements(Set<ServiceRequirement> serviceRequirements) {
        this.serviceRequirements = serviceRequirements;
        return this;
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceCategory, getPartyAssignedToRole(), getStartDate());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserPartyRole that)) return false;
        return Objects.equals(serviceCategory, that.getServiceCategory()) && Objects.equals(getPartyAssignedToRole(), that.getPartyAssignedToRole()) && Objects.equals(getStartDate(), that.getStartDate());
    }

    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    protected UserPartyRole setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
        return this;
    }

    @Override
    public Integer getId() {
        return super.getId();
    }

    @Override
    public UserPartyRole setName(String name) {
        super.setName(name);
        return this;
    }

    @Override
    public UserPartyRole setPartyAssignedToRole(Party partyAssignedToRole) {
        super.setPartyAssignedToRole(partyAssignedToRole);
        return this;
    }


}
