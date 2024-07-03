package com.futuredyme.Entities.Roles.Party.Provider;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationship;
import com.futuredyme.Entities.Calendar.Calendar;
import com.futuredyme.Entities.Roles.Party.PartyRole;
import com.futuredyme.Entities.Roles.Party.Role;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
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
public class ProviderRole extends Role implements PartyRole<ProviderRole>, EntityWithType<ProviderRole, ProviderRoleType, ProviderRoleTypeDto>, SelfSerializing<ProviderRole, ProviderRoleDto, Long> {

    public static final String CAMEL_CASE = "providerRole";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_domain_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private KnowledgeDomain knowledgeDomain;

    @OneToMany(mappedBy = "fromPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;
    @OneToMany(mappedBy = "providerRole")
    private Collection<WorkTaskSeries> workTaskSeries = new ArrayList<>();
    @OneToMany(mappedBy = "providerRole", cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<ProviderRoleAvailability> providerRoleAvailability = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "type_id")
    private ProviderRoleType type;

    public ProviderRole(Party party) {
        setParty(party);
        setStartDate(LocalDateTime.now());
        getCalendars().add(new Calendar(this));
        party.getProviderRoles().add(this);
    }

    public ProviderRole(KnowledgeDomain knowledgeDomain, Party party) {
        setKnowledgeDomain(knowledgeDomain);
        setParty(party);
        setStartDate(LocalDateTime.now());
        getCalendars().add(new Calendar(this));
        party.getProviderRoles().add(this);
    }

    protected ProviderRole() {
    }


    public ProviderRoleType getType() {
        return type;
    }

    public void setType(ProviderRoleType type) {
        this.type = type;
    }

    @Override
    public ProviderRole getRoleType() {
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
        if (getId() != null && that.getId() != null) return getId().equals(that.getId());
        return Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(getStartDate(), that.getStartDate()) && Objects.equals(party, that.getParty());
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    public void setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        this.knowledgeDomain = knowledgeDomain;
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

    public void setName(String name) {
        super.setName(name);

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

    public Collection<ProviderRoleAvailability> getProviderAvailabilities() {
        return providerRoleAvailability;
    }

    public void setProviderAvailability(Collection<ProviderRoleAvailability> providerRoleAvailability) {
        this.providerRoleAvailability = providerRoleAvailability;
    }

    @Override
    public ProviderRoleDto convertToDto() {
        return ProviderRoleDto.extract(this);
    }
}
