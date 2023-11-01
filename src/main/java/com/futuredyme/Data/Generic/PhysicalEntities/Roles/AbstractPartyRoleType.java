package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class AbstractPartyRoleType {
    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "partyRoleType", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    Set<PartyRole> partyRoles = new HashSet<>();
    @Id
    @GeneratedValue
    protected Integer partyRoleTypeId;
    private boolean personCanPerformRole = true;
    private boolean partyGroupCanPerformRole = true;
    private long roleInstanceLimit = Long.MAX_VALUE;

    public boolean checkPartyCanPerformRole(Party proposedParty) {
         return (personCanPerformRole && proposedParty.getClass() == Person.class) ||
                 (partyGroupCanPerformRole && proposedParty.getClass() == PartyGroup.class);
    }

    public long getRoleInstanceLimit() {
        return roleInstanceLimit;
    }

    public void setRoleInstanceLimit(long roleInstanceLimit) {
        this.roleInstanceLimit = roleInstanceLimit;
    }

    public boolean isPartyGroupCanPerformRole() {
        return partyGroupCanPerformRole;
    }

    public void setPartyGroupCanPerformRole(boolean partyGroupCanPerformRole) {
        this.partyGroupCanPerformRole = partyGroupCanPerformRole;
    }

    public Set<PartyRole> getPartyRoleInstances() {
        return partyRoles;
    }

    public void setPartyRoleInstances(Set<PartyRole> partyRolesOfTypeInstance) {
        this.partyRoles = partyRolesOfTypeInstance;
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
    private void setGenericName() {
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
        if (o == null || getClass() != o.getClass()) return false;
        AbstractPartyRoleType that = (AbstractPartyRoleType) o;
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

    public boolean isPersonCanPerformRole() {
        return personCanPerformRole;
    }

    public void setPersonCanPerformRole(boolean personCanPerformRole) {
        this.personCanPerformRole = personCanPerformRole;
    }
}
