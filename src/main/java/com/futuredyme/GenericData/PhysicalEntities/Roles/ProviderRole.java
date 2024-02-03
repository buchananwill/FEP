package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.Calendar.Calendar;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDateTime;
import java.util.*;


@NamedEntityGraph(
        name = "providerPartyRole.subgraph",
        attributeNodes = {
                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                @NamedAttributeNode(value = "party")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                        }
                ),
        }
)
@Entity
@Table(name = "provider_role")
@Audited
public class ProviderRole extends Role implements PartyRole<ProviderRole> {

    @Override
    public ProviderRole getRoleType() {
        return this;
    }

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "knowledge_domain_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private KnowledgeDomain knowledgeDomain;

    @OneToMany(mappedBy = "fromPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();
    @OneToMany(mappedBy = "providerRole", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceCompetency> serviceCompetencies = new LinkedHashSet<>();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id")
    private Party party;

    public ProviderRole(KnowledgeDomain knowledgeDomain, Party party) {
        setKnowledgeDomain(knowledgeDomain);
        setParty(party);
        setStartDate(LocalDateTime.now());
        setDefaultCalendar(new Calendar(this));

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
        return Objects.hash(knowledgeDomain, getStartDate(), party);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProviderRole that)) return false;
        return Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(getStartDate(), that.getStartDate()) && Objects.equals(party, that.getParty());
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    protected ProviderRole setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        this.knowledgeDomain = knowledgeDomain;
        return this;
    }

    public ProviderRole setName(String name) {
        super.setName(name);
        return this;
    }

    public ProviderRole setParty(Party party) {
        this.party = party;
        return this;
    }

    @Override
    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationships;
    }

    protected void setPartyRoleRelationships(Collection<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
    }

    protected void setId(Integer id) {
        super.setId(id);
    }

    @Override
    public Party getParty() {
        return this.party;
    }
}
