package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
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
public class ProviderRole implements PartyRole<ProviderRole> {

    @Override
    public ProviderRole getRoleType() {
        return this;
    }

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "knowledge_domain_id", nullable = false)
    private KnowledgeDomain knowledgeDomain;

    @OneToMany(mappedBy = "fromPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();
    @OneToMany(mappedBy = "providerRole", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceCompetency> serviceCompetencies = new LinkedHashSet<>();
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
    private Party partyAssignedToRole;

    public ProviderRole(KnowledgeDomain knowledgeDomain, Party partyAssignedToRole) {
        setKnowledgeDomain(knowledgeDomain);
        setPartyAssignedToRole(partyAssignedToRole);
        setStartDate(LocalDateTime.now());

    }

    protected ProviderRole() {
    }

    public Set<ServiceCompetency> getServiceCompetencies() {
        return serviceCompetencies;
    }

    protected ProviderRole setServiceCompetencies(Set<ServiceCompetency> serviceCompetencies) {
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
        if (!(o instanceof ProviderRole that)) return false;
        return Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(getStartDate(), that.getStartDate());
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    protected ProviderRole setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        this.knowledgeDomain = knowledgeDomain;
        return this;
    }

    public ProviderRole setName(String name) {
        this.name = name;
        return this;
    }

    public ProviderRole setPartyAssignedToRole(Party partyAssignedToRole) {
        this.partyAssignedToRole = partyAssignedToRole;
        return this;
    }

    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationships;
    }

    protected void setPartyRoleRelationships(Collection<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
    }

    @Override
    public LocalDateTime getStartDate() {
        return this.startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    @Override
    public LocalDateTime getThruDate() {
        return this.thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    @Override
    public Integer getId() {
        return id;
    }

    protected void setId(Integer id) {
        this.id = id;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Party getParty() {
        return this.partyAssignedToRole;
    }
}
