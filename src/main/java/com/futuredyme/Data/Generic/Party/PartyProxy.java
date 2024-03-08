package com.futuredyme.Data.Generic.Party;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "party_proxy")
@Audited
public class PartyProxy extends Party{
    public static final String PARTY_PROXY = "Party Proxy";
    @Column(name = "name")
    private String name;

    @Override
    public String getPartyType() {
        return PARTY_PROXY;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
