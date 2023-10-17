package com.futuredyme.Data.Generic.PhysicalEntities.Party;


import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
public class PartyGroupType {
    
    @Id
    @GeneratedValue
    private Integer partyGroupTypeId;

    @Column(unique = true)
    String name = "";

    public Set<PartyGroup> getPartyGroupsOfType() {
        return partyGroupsOfType;
    }

    public void setPartyGroupsOfType(Set<PartyGroup> partyGroupsOfType) {
        this.partyGroupsOfType = partyGroupsOfType;
    }

    @OneToMany(mappedBy = "partyGroupType")
    Set<PartyGroup> partyGroupsOfType = new HashSet<>();

    public PartyGroupType() {
    }

    public PartyGroupType(String name) {
        this.name = name;
    }

    public Integer getPartyGroupTypeId() {
        return partyGroupTypeId;
    }

    public void setPartyGroupTypeId(Integer partyGroupTypeId) {
        this.partyGroupTypeId = partyGroupTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyGroupType that)) return false;
        if (partyGroupTypeId != null && that.partyGroupTypeId != null)
            return Objects.equals(partyGroupTypeId, that.partyGroupTypeId);
        else return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        if (partyGroupTypeId != null)
            return Objects.hash(partyGroupTypeId);
        else return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "PartyGroupType{" +
                "'" + name + '\'' +
                '}';
    }
    
}
