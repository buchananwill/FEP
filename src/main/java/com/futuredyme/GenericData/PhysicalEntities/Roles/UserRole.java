package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.Calendar.Calendar;
import com.futuredyme.GenericData.Services.ServiceCategory;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;


import java.time.LocalDateTime;
import java.util.*;


@NamedEntityGraph(
        name = UserRole.USER_PARTY_ROLE,
        attributeNodes = {
                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph"),
                @NamedAttributeNode(value = "party"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceCategory.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                        }
                ),

        }
)
@Entity
@Table(name = "user_role")
@Audited
public class UserRole extends Role implements PartyRole<UserRole> {

    public static final String USER_PARTY_ROLE = "userPartyRole";
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_category_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private ServiceCategory serviceCategory;
    @OneToMany(mappedBy = "toPartyRole")

    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();
    @OneToMany(mappedBy = "userRole", cascade = CascadeType.ALL, orphanRemoval = true)

    private Set<ServiceRequirement> serviceRequirements = new LinkedHashSet<>();


    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private Party party;
    public UserRole(ServiceCategory serviceCategory, Party party) {
        setServiceCategory(serviceCategory);
        setParty(party);
        setStartDate(LocalDateTime.now());
        setDefaultCalendar(new Calendar(this));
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

    public Party getParty() {
        return this.party;
    }

    protected UserRole setParty(Party partyAssignedToRole) {
        this.party = partyAssignedToRole;
        return this;
    }

    public UserRole setName(String name) {
        super.setName(name);
        return this;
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
}
