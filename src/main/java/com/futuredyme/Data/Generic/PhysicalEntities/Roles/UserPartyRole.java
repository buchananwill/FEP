package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;


@NamedEntityGraph(
        name = EntityGraphNames.USER_PARTY_ROLE,
        attributeNodes = {
                @NamedAttributeNode(value = "userRoleType", subgraph = "subgraph.serviceProductType"),
                @NamedAttributeNode(value = "partyAssignedToRole"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.serviceProductType",
                        type = KnowledgeDomain.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategory"),
                                @NamedAttributeNode(value = "knowledgeLevel"),
                                @NamedAttributeNode(value = "knowledgeDomain")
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
    @JoinColumn(name = "service_role_type_id")
    protected ServiceProductType userRoleType;



    @OneToMany(mappedBy = "toPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();


    public UserPartyRole(ServiceProductType userRoleType, Party partyAssignedToRole) {
        this.userRoleType = userRoleType;
        setPartyAssignedToRole(partyAssignedToRole);
        setStartDate(LocalDateTime.now());
        userRoleType.getUserPartyRoles().add(this);

    }

    protected UserPartyRole() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(userRoleType, getPartyAssignedToRole(), getStartDate(), this.getClass());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProviderPartyRole that)) return false;
        return Objects.equals(userRoleType, that.getServiceProductType()) && Objects.equals(getPartyAssignedToRole(), that.getPartyAssignedToRole()) && Objects.equals(getStartDate(), that.getStartDate());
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

    public ServiceProductType getServiceProductType() {
        if (userRoleType ==null)
            throw new IllegalStateException("Type must be assigned to properly initialise role");
        return userRoleType;
    }

    @Override
    public UserPartyRole setServiceProductType(ServiceProductType serviceProductType) {
        this.userRoleType = serviceProductType;
        return this;
    }


    @Override
    public Integer getId() {
        return super.getId();
    }

    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationships;
    }

    public void setPartyRoleRelationships(Collection<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
    }


}
