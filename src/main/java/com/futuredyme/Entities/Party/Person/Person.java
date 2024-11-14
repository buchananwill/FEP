package com.futuredyme.Entities.Party.Person;

import com.futuredyme.Dto.PersonDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Party.PartyType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.springframework.lang.NonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.futuredyme.Entities.Party.Person.PersonName.Ordinals.FAMILY_NAME;
import static com.futuredyme.Entities.Party.Person.PersonName.Ordinals.PERSONAL_NAME;


@Getter
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public class Person extends Party implements SelfSerializing<Person, PersonDto, Long> {

    public static final String PERSON = "Person";
    public static final int PERSONAL_NAME_ORDINAL = PERSONAL_NAME.ordinal();
    public static final int FAMILY_NAME_ORDINAL = FAMILY_NAME.ordinal();
    @OneToMany(
            mappedBy = "person", orphanRemoval = true, cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @OrderBy("nameOrdinal")
    @Fetch(FetchMode.SUBSELECT)
    private List<PersonName> personNames = new ArrayList<>();

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "person_name_splitting_strategy", nullable = false)
    private PersonName.PersonNameStrategy personNameStrategy = PersonName.PersonNameStrategy.FAMILY_NAME_FIRST_PERSONAL_NAME_SECOND;


    public Person() {
    }


    public Person(@NonNull PersonDto personDto) {
        setFamilyName(personDto.lName());
        setPersonalName(personDto.fName());
        setDateOfBirth(personDto.dateOfBirth());
    }


    @Override
    public PartyType getPartyType() {
        return PartyType.PERSON;
    }

    public String getName() {
        return getPersonalAndFamilyNames();
    }

    /**
     * Takes comma separated list of names if first or last name unknown, must provide comma with blank entry.
     */
    @Override
    public void setName(String name) {
        if (!name.contains(",")) throw new IllegalArgumentException("Invalid format for parsing person name: must include at least one comma to separate family and personal names.");
        String[] split = name.split(",");
        String personalName = split[0];
        String familyName = split[1];

        setPersonalName(personalName);
        setFamilyName(familyName);

        Arrays.stream(split).skip(2).forEach(this::addOtherName);

    }

    private void addOtherName(String name) {
        personNames.add(new PersonName(name, this, personNames.size()));
    }


    public void setFamilyName(String familyName) {
        if (personNames.isEmpty()) {
            personNames.add(new PersonName(familyName, this, FAMILY_NAME_ORDINAL));
        } else {
            personNames.get(FAMILY_NAME_ORDINAL).setValue(familyName);
        }
    }

    public void setPersonalName(String personalName) {
        if (personNames.isEmpty()) {
            setFamilyName("");
        }
        if (personNames.size() < 2) {
            personNames.add(new PersonName(personalName, this, PERSONAL_NAME_ORDINAL));
        } else {
            personNames.get(PERSONAL_NAME_ORDINAL).setValue(personalName);
        }
    }


    public String getPersonalAndFamilyNames() {
        return getPersonalName() + " " + getFamilyName();
    }

    public String getPersonalName() {
        return personNames.size() > 1 ? personNames.get(PERSONAL_NAME_ORDINAL).getValue() : "";
    }

    public String getFamilyName() {
        return !personNames.isEmpty() ? personNames.get(FAMILY_NAME_ORDINAL).getValue() : "";
    }

    public String getFullName() {
        return getPersonalName() + " " + getOtherNames() + " " + getFamilyName();
    }

    public String getOtherNames() {
        if (personNames.size() < 3) return "";
        return String.join(" ", personNames.stream().map(PersonName::getValue).toList());
    }

    @Override
    public String toString() {

        return "{name='" + getPersonalAndFamilyNames() + "'" +
                " getId=" + id +
                '}';
    }

    @Override
    public PersonDto convertToDto() {
        return new PersonDto(
                getId(),
                getDateOfBirth(),
                getPersonalName(),
                getFamilyName()
        );
    }


}
