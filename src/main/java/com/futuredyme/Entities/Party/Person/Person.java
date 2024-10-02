package com.futuredyme.Entities.Party.Person;

import com.futuredyme.Dto.PersonDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Party.PartyType;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;


@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public class Person extends Party implements SelfSerializing<Person, PersonDto, Long> {

    public static final String PERSON = "Person";
    public static final int PERSONAL_NAME_ORDINAL = 1;
    public static final int FAMILY_NAME_ORDINAL = 0;
    @OneToMany(
            mappedBy = "person", orphanRemoval = true, cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @OrderBy("nameOrdinal")
    @Fetch(FetchMode.SUBSELECT)
    private List<PersonNameJoin> personNameJoins = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "person_name_splitting_strategy", nullable = false)
    private PersonName.PersonNameStrategy personNameStrategy = PersonName.PersonNameStrategy.FAMILY_NAME_FIRST_PERSONAL_NAME_SECOND;

    public Person(PersonName personalName, PersonName familyName) {
        personNameJoins.add(new PersonNameJoin(familyName, this, 0));
        personNameJoins.add(new PersonNameJoin(personalName, this, 1));

    }

    public Person(String personalName, String familyName) {
        setFamilyName(familyName);
        setPersonalName(personalName);

    }

    public Person() {
    }

    public PersonName.PersonNameStrategy getPersonNameStrategy() {
        return personNameStrategy;
    }

    public void setPersonNameStrategy(PersonName.PersonNameStrategy personNameStrategy) {
        this.personNameStrategy = personNameStrategy;
    }

    @Override
    public PartyType getPartyType() {
        return PartyType.PERSON;
    }

    public String getName() {
        return getPersonalAndFamilyNames();
    }

    @Override
    public void setName(String name) {
        String[] split = name.split(",");
        String personalName = null;
        String familyName = null;
        switch (personNameStrategy) {
            case PERSONAL_NAME_FIRST_FAMILY_NAME_LAST -> {
                personalName = split[0];
                familyName = split[split.length-1];
            }
            case FAMILY_NAME_FIRST_PERSONAL_NAME_SECOND ->{
                personalName = split[1];
                familyName = split[0];
            }

        }
                List<PersonNameJoin> currentPersonNameJoins = getPersonNameJoins();
                currentPersonNameJoins.get(0).setPersonName(new PersonName(personalName));
                currentPersonNameJoins.get(1).setPersonName(new PersonName(familyName));
    }

    public List<PersonNameJoin> getPersonNameJoins() {
        return personNameJoins;
    }

    public void setPersonNameJoins(List<PersonNameJoin> personNameJoins) {
        this.personNameJoins = personNameJoins;
    }

    public String getPersonalAndFamilyNames() {
        return getPersonalName() + " " + getFamilyName();
    }

    public String getPersonalName() {
        return personNameJoins.size() > 1 ? personNameJoins.get(PERSONAL_NAME_ORDINAL).getPersonName().toString() : "";
    }

    public String getFamilyName() {
        return !personNameJoins.isEmpty() ? personNameJoins.get(FAMILY_NAME_ORDINAL).getPersonName().toString() : "";
    }

    public void setFamilyName(String familyName) {
        personNameJoins.add(0, new PersonNameJoin(PersonName.Factory.computeIfAbsent(familyName), this, 0));
    }

    public void setPersonalName(String personalName) {
        if (personNameJoins.isEmpty()) {
            setFamilyName("");
        }
        personNameJoins.add(

                new PersonNameJoin(PersonName.Factory.computeIfAbsent(personalName), this, 1));

    }

    public String getFullName() {
        return getPersonalName() + " " + getMiddleNames() + " " + getFamilyName();
    }

    public String getMiddleNames() {
        if (personNameJoins.size() < 3) return "";
        return String.join(" ", personNameJoins.stream().map(PersonNameJoin::getPersonName).map(PersonName::toString).toList());
    }

    public void setMiddleNames(List<PersonName> list) {
        if (personNameJoins.size() < 3) {
            this.setFamilyName("");
            this.setPersonalName("");
        }
        for (int i = 0; i < list.size(); i++) {
            PersonNameJoin personNameJoin = new PersonNameJoin(list.get(i), this, i + 2);
            personNameJoins.add(i+2, personNameJoin);
        }
    }

    public void addMiddleName(String middleName) {
        personNameJoins.add(new PersonNameJoin(PersonName.Factory.computeIfAbsent(middleName), this, personNameJoins.size()));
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
