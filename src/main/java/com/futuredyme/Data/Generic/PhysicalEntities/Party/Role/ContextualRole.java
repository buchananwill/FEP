package com.futuredyme.Data.Generic.PhysicalEntities.Party.Role;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public abstract class ContextualRole {
    @Id
    @GeneratedValue
    protected Integer contextualRoleId;

    String contextualRoleName;

    public ContextualRole() {
    }

    public Integer getContextualRoleId() {
        return contextualRoleId;
    }

    public void setContextualRoleId(Integer contextualRoleId) {
        this.contextualRoleId = contextualRoleId;
    }

    public String getContextualRoleName() {
        return contextualRoleName;
    }

    public void setContextualRoleName(String contextualRoleName) {
        this.contextualRoleName = contextualRoleName;
    }
}
