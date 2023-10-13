package com.futuredyme.Data.Generic.Party.Role;

import com.futuredyme.Data.Generic.Party.Type.Party;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public abstract class DeclarativeRole {

    @Id
    @GeneratedValue
    private Integer declarativeRoleId;

    private String roleName = "";

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Party> qualifiedParties = new HashSet<>();

    public DeclarativeRole() {
    }

    public Integer getDeclarativeRoleId() {
        return declarativeRoleId;
    }

    public void setDeclarativeRoleId(Integer declarativeRoleId) {
        this.declarativeRoleId = declarativeRoleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public Set<Party> getQualifiedParties() {
        return qualifiedParties;
    }

    public void setQualifiedParties(Set<Party> qualifiedParties) {
        this.qualifiedParties = qualifiedParties;
    }
}
