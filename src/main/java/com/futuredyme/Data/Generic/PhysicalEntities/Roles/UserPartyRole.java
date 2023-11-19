package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;


@NamedEntityGraph(
        name = EntityGraphNames.USER_PARTY_ROLE,
        attributeNodes = {
                @NamedAttributeNode(value = "userRoleType", subgraph = "subgraph.partyRoleType"),
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "partyAssignedToRole"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.partyRoleType",
                        type = ServiceRoleType.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "serviceProductType", subgraph = "subgraph.serviceProductType"),
                        }
                ),
                @NamedSubgraph(
                        name = "subgraph.serviceProductType",
                        type = ServiceCategory.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategory")
                        }
                )
        }

)
@Entity
@NamedQueries({
        @NamedQuery(name = "UserPartyRole.findByName", query = "select u from UserPartyRole u where u.name = :name"),
        @NamedQuery(name = "UserPartyRole.findByPartyAssignedToRole_Id", query = "select u from UserPartyRole u where u.partyAssignedToRole.id in :idSet")
})

public class UserPartyRole extends ServicePartyRole {


    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    protected ServiceRoleType userRoleType;
    @Id
    @GeneratedValue
    private Integer id;
    private String name = "";
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private Party partyAssignedToRole;



    private LocalDateTime startDate;
    private LocalDateTime thruDate;
    @OneToMany(mappedBy = "toPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServicePartyRole that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public LocalDateTime getStartDate() {
        return startDate;
    }

    @Override
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    @Override
    public LocalDateTime getThruDate() {
        return thruDate;
    }

    @Override
    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserPartyRole setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public Party getPartyAssignedToRole() {
        return partyAssignedToRole;
    }

    @Override
    public UserPartyRole setPartyAssignedToRole(Party partyProposedForRole) {
        if (getServiceRoleType().checkPartyCanPerformRole(partyProposedForRole)) {
            if (this.name == null)
                setName(this.userRoleType.toString() + " " + partyProposedForRole.getId().toString());
            this.partyAssignedToRole = partyProposedForRole;
        } else
            throw new IllegalArgumentException("Party " + partyProposedForRole + " not suitable for role of type " + getServiceRoleType());
        return this;
    }

    @Override
    public ServiceRoleType getServiceRoleType() {
        if (userRoleType ==null)
            throw new IllegalStateException("Type must be assigned to properly initialise role");
        return userRoleType;
    }

    @Override
    public UserPartyRole setServiceRoleType(ServiceRoleType genericPartyRoleType) {
        this.userRoleType = genericPartyRoleType;
        return this;
    }

    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationships;
    }

    public void setPartyRoleRelationships(Collection<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
    }
}
