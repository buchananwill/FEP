package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class PartyProxy extends Party{
    @Column(name = "name")
    private String name;


    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
