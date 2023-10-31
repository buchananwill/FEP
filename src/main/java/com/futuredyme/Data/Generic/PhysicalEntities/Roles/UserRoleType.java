package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import jakarta.persistence.Entity;

@Entity
public class UserRoleType extends AbstractPartyRoleType<UserRoleType>{
    public UserRoleType(String userTypeName) {
        super();
        setName(userTypeName);
    }

    public UserRoleType() {
    }
}

