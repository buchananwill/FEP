package com.futuredyme.GenericData.PhysicalEntities.Party;

import com.futuredyme.GenericData.Interfaces.IntegerIdentifiable;
import com.futuredyme.GenericData.Interfaces.Nameable;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.Objects;


@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public abstract class Party implements Nameable, IntegerIdentifiable {
    @Id
    @GeneratedValue
    protected Integer id;
    private LocalDate dateOfBirth;

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Integer getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public abstract String getPartyType();


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Party party)) return false;
        return Objects.equals(id, party.getId());
    }
}
