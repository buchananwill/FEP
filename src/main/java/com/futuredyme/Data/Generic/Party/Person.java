package com.futuredyme.Data.Generic.Party;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;


@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public class Person extends Party {

    public static final String PERSON = "Person";
    @OneToMany(
            mappedBy = "person", orphanRemoval = true, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @OrderBy("nameOrdinal")
    private List<PersonNameJoin> personNameJoins = new ArrayList<>();

    public Person(PersonName personalName, PersonName familyName) {
        personNameJoins.add(new PersonNameJoin(familyName, this, 0));
        personNameJoins.add(new PersonNameJoin(personalName, this, 1));
        this.closureManager.addRecursiveRelationship();
    }

    public Person(String personalName, String familyName) {
        setFamilyName(familyName);
        setPersonalName(personalName);
        this.closureManager.addRecursiveRelationship();
    }

    protected Person() {
    }

    @Override
    public String getPartyType() {
        return PERSON;
    }

    public List<PersonNameJoin> getPersonNameJoins() {
        return personNameJoins;
    }

    public void setPersonNameJoins(List<PersonNameJoin> personNameJoins) {
        this.personNameJoins = personNameJoins;
    }

    public String getName() {
        return getPersonalAndFamilyNames();
    }

    public String getPersonalAndFamilyNames() {
        return getPersonalName() + " " + getFamilyName();
    }

    public String getPersonalName() {
        return personNameJoins.size() > 1 ? personNameJoins.get(1).getPersonName().toString() : "";
    }

    public String getFamilyName() {
        return !personNameJoins.isEmpty() ? personNameJoins.get(0).getPersonName().toString() : "";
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
}
