package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import jakarta.persistence.*;

@Entity
public class GenericPartyRoleType extends AbstractPartyRoleType<GenericPartyRoleType> {

    public GenericPartyRoleType() {
    }

    public GenericPartyRoleType(String name) {
        this.name = name;
    }

}

