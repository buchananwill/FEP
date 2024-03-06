package com.futuredyme.Data.Generic.Party;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyNode;
import com.futuredyme.ServiceLayers.Dto.Generic.PartyDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.*;


@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public abstract class Party implements Nameable, LongIdentifiable {

    @Id
    @GeneratedValue
    protected Long id;
    private LocalDate dateOfBirth;



    @OneToMany(mappedBy = "party", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<PartyNode> partyNodes = new LinkedHashSet<>();

    public Set<PartyNode> getPartyGraphNodes() {
        return partyNodes;
    }

    public void setPartyGraphNodes(Set<PartyNode> partyNodes) {
        this.partyNodes = partyNodes;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Party party)) return false;
        return Objects.equals(id, party.getId());
    }

    public Long getId() {
        return id;
    }

    public abstract String getPartyType();

}
