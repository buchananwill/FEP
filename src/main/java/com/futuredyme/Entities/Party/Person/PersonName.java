package com.futuredyme.Entities.Party.Person;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.*;

@Entity
@Table(name = "person_name")
@Audited
public class PersonName {

    @Id
    @GeneratedValue
    private Long id;

    @Getter
    @Setter
    private String value = "";

    @Setter
    @Getter
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private Person person;

    @Setter
    @Getter
    @NotNull
    @Column(name = "name_ordinal", nullable = false)
    private Integer nameOrdinal;

    protected PersonName() {
    }

    public PersonName(String value, Person person, Integer nameOrdinal) {
        this.value = value;
        this.person = person;
        this.nameOrdinal = nameOrdinal;
    }

    public PersonName(String value) {
        this.value = value;
    }

    @Override
    public int hashCode() {
        if (id != null) return id.hashCode();
        return Objects.hash(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PersonName name1)) return false;
        if (id==null) return Objects.equals(value, name1.getValue());
        else return id.equals(name1.getId());
    }

    @Override
    public String toString() {
        return value;
    }


    private Long getId() {
        return id;
    }

    public enum PersonNameStrategy {
        FAMILY_NAME_FIRST_PERSONAL_NAME_SECOND,
        PERSONAL_NAME_FIRST_FAMILY_NAME_LAST
    }

    public enum Ordinals {
        FAMILY_NAME, PERSONAL_NAME, OTHER_NAMES
    }
}

