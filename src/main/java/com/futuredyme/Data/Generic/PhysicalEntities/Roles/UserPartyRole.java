package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import jakarta.persistence.Entity;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.NamedSubgraph;

@NamedEntityGraph(
        name = "userPartyRole",
        attributeNodes = {
                @NamedAttributeNode(value = "partyRoleType", subgraph = "subgraph.partyRoleType"),
                @NamedAttributeNode(value = "partyRoleId"),
                @NamedAttributeNode(value = "roleName"),
                @NamedAttributeNode(value = "partyAssignedToRole"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.partyRoleType",
                        type = ServiceRoleType.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "serviceProductCategory", subgraph = "subgraph.serviceProductCategory"),
                                @NamedAttributeNode(value = "parentType", subgraph = "parentTypeSubgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "parentTypeSubgraph",
                        type = ServiceRoleType.class,
                        attributeNodes = {
                                @NamedAttributeNode("serviceProductCategory"),
                                @NamedAttributeNode(value = "parentType")
                        }
                ),
                @NamedSubgraph(
                        name = "subgraph.serviceProductCategory",
                        type = ServiceProductCategory.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "serviceProductCategoryId"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceProductCategoryType")
                        }
                )
        }
)
@Entity
public class UserPartyRole extends ServicePartyRole {


    @Override
    public UserPartyRole setRoleName(String roleName) {
                super.setRoleName(roleName);
        return this;
    }

    @Override
    public UserPartyRole setPartyAssignedToRole(Party partyProposedForRole) {
                super.setPartyAssignedToRole(partyProposedForRole);
        return this;
    }

    @Override
    public UserPartyRole setPartyRoleType(ServiceRoleType genericPartyRoleType) {
                super.setPartyRoleType(genericPartyRoleType);
        return this;
    }
}
