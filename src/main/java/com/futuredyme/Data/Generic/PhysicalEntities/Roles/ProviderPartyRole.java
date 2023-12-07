package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;


@NamedEntityGraph(
        name = "providerPartyRole.subgraph",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                @NamedAttributeNode(value = "partyAssignedToRole", subgraph = "partyAssignedTolRole.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                        }
                ),
                @NamedSubgraph(
                        name = "partyAssignedTolRole.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
@Entity
@Table(name = "provider_party_role")
public class ProviderPartyRole extends ServicePartyRole {

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "knowledge_domain_id", nullable = false)
    private KnowledgeDomain knowledgeDomain;

    @OneToMany(mappedBy = "fromPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();
    @OneToMany(mappedBy = "providerPartyRole", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceCompetency> serviceCompetencies = new LinkedHashSet<>();

    public ProviderPartyRole(KnowledgeDomain knowledgeDomain, Party partyAssignedToRole) {
        setKnowledgeDomain(knowledgeDomain);
        setPartyAssignedToRole(partyAssignedToRole);
        setStartDate(LocalDateTime.now());

    }

    protected ProviderPartyRole() {
    }

    public Set<ServiceCompetency> getServiceCompetencies() {
        return serviceCompetencies;
    }

    protected ProviderPartyRole setServiceCompetencies(Set<ServiceCompetency> serviceCompetencies) {
        this.serviceCompetencies = serviceCompetencies;
        return this;
    }

    @Override
    public int hashCode() {
        return Objects.hash(knowledgeDomain, getStartDate());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProviderPartyRole that)) return false;
        return Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(getStartDate(), that.getStartDate());
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    protected ProviderPartyRole setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        this.knowledgeDomain = knowledgeDomain;
        return this;
    }

    @Override
    public ProviderPartyRole setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public ProviderPartyRole setPartyAssignedToRole(Party partyAssignedToRole) {
        super.setPartyAssignedToRole(partyAssignedToRole);
        return this;
    }

    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationships;
    }

    protected void setPartyRoleRelationships(Collection<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
    }
}
