package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
@Entity
public class PartyRoleType {

    @Id
    @GeneratedValue
    private Integer partyRoleTypeId;

    @Column(unique = true)
    String name = "";

    public Set<PartyRole> getPartyRolesOfType() {
        return partyRolesOfType;
    }

    public void setPartyRolesOfType(Set<PartyRole> partyRolesOfType) {
        this.partyRolesOfType = partyRolesOfType;
    }

    @OneToMany(mappedBy = "partyRoleType")
    Set<PartyRole> partyRolesOfType = new HashSet<>();

    public PartyRoleType() {
    }



    public PartyRoleType(String name) {
        this.name = name;
    }

    public Integer getPartyRoleTypeId() {
        return partyRoleTypeId;
    }

    public void setPartyRoleTypeId(Integer partyRoleTypeId) {
        this.partyRoleTypeId = partyRoleTypeId;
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
        if (!(o instanceof PartyRoleType that)) return false;
        if (partyRoleTypeId != null && that.partyRoleTypeId != null)
            return Objects.equals(partyRoleTypeId, that.partyRoleTypeId);
        else return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        if (partyRoleTypeId != null)
            return Objects.hash(partyRoleTypeId);
        else return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "PartyRoleType{" +
                "'" + name + '\'' +
                '}';
    }
    
}
