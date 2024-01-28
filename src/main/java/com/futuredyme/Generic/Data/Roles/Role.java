package com.futuredyme.Generic.Data.Roles;

import com.futuredyme.Generic.Data.Party.Party;
import com.futuredyme.Generic.Data.Party.Person;
import com.futuredyme.Generic.MetaData.Types.RoleType;
import com.futuredyme.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Generic.Calendar.Calendar;
import com.futuredyme.Generic.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Role {

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "knowledge_domain_id", nullable = false)
    protected KnowledgeDomain knowledgeDomain;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id")
    protected Party party;

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "role_type_id", nullable = false)
    private RoleType roleType;

    @Basic(fetch = FetchType.EAGER)
    private String name = "";
    @Basic
    private LocalDateTime startDate;
    @Basic
    private LocalDateTime thruDate;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "primary_calendar_id", unique = true)
    private Calendar primaryCalendar;
    @OneToMany(mappedBy = "fromPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();
    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceCompetency> serviceCompetencies = new LinkedHashSet<>();

    public Role(KnowledgeDomain knowledgeDomain, Party newPerson) {
        this.knowledgeDomain = knowledgeDomain;
        this.party = newPerson;
    }

    public Role() {

    }

    public RoleType getRoleType() {
        return roleType;
    }

    public void setRoleType(RoleType roleType) {
        this.roleType = roleType;
    }

    public Calendar getPrimaryCalendar() {
        return primaryCalendar;
    }

    protected void setPrimaryCalendar(Calendar primaryCalendar) {
        this.primaryCalendar = primaryCalendar;
    }





    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationships;
    }

    protected void setPartyRoleRelationships(Collection<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
    }

    public LocalDateTime getThruDate() {
        return this.thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        setId(id);
    }

    public String getName() {
        return this.name;
    }

    public Role setName(String name) {
        this.name = name;
        return this;
    }

    public Set<ServiceCompetency> getServiceCompetencies() {
        return serviceCompetencies;
    }

    protected Role setServiceCompetencies(Set<ServiceCompetency> serviceCompetencies) {
        this.serviceCompetencies = serviceCompetencies;
        return this;
    }

    @Override
    public int hashCode() {
        return Objects.hash(knowledgeDomain, getStartDate(), party);
    }

    public LocalDateTime getStartDate() {
        return this.startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Role that)) return false;
        return Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(getStartDate(), that.getStartDate()) && Objects.equals(party, that.getParty());
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    public Party getParty() {
        return this.party;
    }

    protected Role setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        this.knowledgeDomain = knowledgeDomain;
        return this;
    }


}
