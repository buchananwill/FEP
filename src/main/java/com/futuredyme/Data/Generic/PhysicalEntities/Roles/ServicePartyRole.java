package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Class needs Builder or Factory pattern to safeguard PartyRoleType null exception.
 * */
@NamedEntityGraph(
        name = EntityGraphNames.SERVICE_PARTY_ROLE,
        attributeNodes = {
                @NamedAttributeNode(value = "partyRoleType", subgraph = "partyRoleTypeSubgraph"),
                @NamedAttributeNode(value = "partyRoleId"),
                @NamedAttributeNode(value = "roleName"),
                @NamedAttributeNode(value = "partyAssignedToRole"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "partyRoleTypeSubgraph",
                        attributeNodes = {
                                @NamedAttributeNode("serviceProductCategory"),
                                @NamedAttributeNode(value = "parentType", subgraph = "parentTypeSubgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "parentTypeSubgraph",
                        attributeNodes = {
                                @NamedAttributeNode("serviceProductCategory"),
                                @NamedAttributeNode(value = "parentType")
                        }
                )
        }
)
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class ServicePartyRole {

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    protected ServiceRoleType partyRoleType;
    @Id
    @GeneratedValue
    private Integer partyRoleId;
    private String roleName = "";
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private Party partyAssignedToRole;
    private LocalDateTime startDate;
    private LocalDateTime thruDate;

    public ServicePartyRole() {
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getThruDate() {
        return thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    public Integer getPartyRoleId() {
        return partyRoleId;
    }

    public void setPartyRoleId(Integer partyRoleId) {
        this.partyRoleId = partyRoleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public ServicePartyRole setRoleName(String roleName) {
        this.roleName = roleName;
        return this;
    }

    public Party getPartyAssignedToRole() {
        return partyAssignedToRole;
    }

    public ServicePartyRole setPartyAssignedToRole(Party partyProposedForRole) {
        if (getPartyRoleType().checkPartyCanPerformRole(partyProposedForRole)) {
            if (this.roleName == null)
                setRoleName(this.partyRoleType.toString() + " " + partyProposedForRole.getParty_id().toString());
            this.partyAssignedToRole = partyProposedForRole;
        } else
            throw new IllegalArgumentException("Party " + partyProposedForRole + " not suitable for role of type " + getPartyRoleType());
        return this;
    }

    public ServiceRoleType getPartyRoleType() {
        if (partyRoleType==null)
            throw new IllegalStateException("Type must be assigned to properly initialise role");
        return partyRoleType;
    }

    public ServicePartyRole setPartyRoleType(ServiceRoleType genericPartyRoleType) {
        this.partyRoleType = genericPartyRoleType;
        return this;
    }

    @Override
    public int hashCode() {
        return Objects.hash(partyRoleId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServicePartyRole that)) return false;
        return Objects.equals(partyRoleId, that.getPartyRoleId());
    }
}
