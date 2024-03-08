package com.futuredyme.Data.Generic.Roles;

import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Calendar.Calendar;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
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
    @OneToMany(mappedBy = "providerRole")
    private Collection<WorkTaskSeries> workTaskSeries;

    public ProviderRole(KnowledgeDomain knowledgeDomain, Party party) {
        setKnowledgeDomain(knowledgeDomain);
        setParty(party);
        setStartDate(LocalDateTime.now());
        getCalendars().add(new Calendar(this));

    }

    protected ProviderRole() {
    }

    @Override
    public ProviderRole getRoleType() {
        return this;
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

    @Override
    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationships;
    }

    protected void setPartyRoleRelationships(Collection<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
    }

    protected void setId(Long id) {
        super.setId(id);
    }

    public ProviderRole setName(String name) {
        super.setName(name);
        return this;
    }

    @Override
    public Party getParty() {
        return this.party;
    }

    public ProviderRole setParty(Party party) {
        this.party = party;
        return this;
    }

    public Collection<WorkTaskSeries> getWorkTaskSeries() {
        return workTaskSeries;
    }

    public void setWorkTaskSeries(Collection<WorkTaskSeries> workTaskSeries) {
        this.workTaskSeries = workTaskSeries;
    }
}
