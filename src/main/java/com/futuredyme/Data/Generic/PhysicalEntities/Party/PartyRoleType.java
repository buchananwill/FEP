package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
@Entity
public class PartyRoleType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "partyRoleType")
    Set<PartyRole> partyRolesOfType = new HashSet<>();
    @Id
    @GeneratedValue
    private Integer partyRoleTypeId;

    public PartyRoleType() {
    }

    public PartyRoleType(String name) {
        this.name = name;
    }

    public Set<PartyRole> getPartyRolesOfType() {
        return partyRolesOfType;
    }

    public void setPartyRolesOfType(Set<PartyRole> partyRolesOfType) {
        this.partyRolesOfType = partyRolesOfType;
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
        if (name.isEmpty()) name = "unnamed party role type";
    }

    @Override
    public int hashCode() {
        if (partyRoleTypeId != null)
            return Objects.hash(partyRoleTypeId);
        else return Objects.hash(name);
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
    public String toString() {
        return "PartyRoleType{" +
                "'" + name + '\'' +
                '}';
    }
    
}
