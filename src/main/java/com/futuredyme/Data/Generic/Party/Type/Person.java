package com.futuredyme.Data.Generic.Party.Type;

import jakarta.persistence.*;

import java.util.*;

@Entity
public class Person extends Party{
    static Long counter = 1L;

    @Transient
    private Long devId = -1L;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REFRESH}, fetch = FetchType.EAGER)
    private PersonName personalName;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REFRESH}, fetch = FetchType.EAGER)
    private PersonName familyName;

    /** Compiler doesn't like these annotations - but they've been tested and work fine.
     * */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "person_personName", // This should match your join table name in the database
            joinColumns = @JoinColumn(name = "person_id"), // This should match your join table's column

            inverseJoinColumns = @JoinColumn(name = "personName_value") // Match your join table's inverse column
    )
    @OrderColumn(name = "middle_name_position")
    private List<PersonName> middleNames = new ArrayList<>();

    public Person(String personalName, String familyName) {
        setFamilyName(familyName);
        setPersonalName(personalName);
        devId = counter++;
    }

    public Person() {
    }

    public String getFullName() {
        return getPersonalName() + " " + getMiddleNames() + " " + getFamilyName();
    }

    public String getPersonalName() {
        return personalName.toString();
    }

    public String getMiddleNames() {
        if (middleNames.isEmpty()) return "";
        return String.join(" ", middleNames.stream().map(PersonName::toString).toList());
    }

    public String getFamilyName() {
        return familyName.toString();
    }

    public void setFamilyName(String familyName) {
        this.familyName = PersonName.Factory.computeIfAbsent(familyName);
    }

    public void setMiddleNames(List<PersonName> list) {
        middleNames.clear();
        middleNames.addAll(list);
    }

    public void setPersonalName(String personalName) {
        this.personalName = PersonName.Factory.computeIfAbsent(personalName);
    }

    public void addMiddleName(String middleName) {
        middleNames.add(PersonName.Factory.computeIfAbsent(middleName));
    }

    public Long getParty_id() {
        return party_id;
    }

    @Override
    public int hashCode() {
        // TODO remove this transient identity option before production.
        if (devId >= 0 ) return Objects.hash(devId);

        return Objects.hash(party_id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person person)) return false;

        // TODO remove this transient identity option before production.
        if (devId >= 0 && person.devId >= 0) return devId == person.devId;

        return party_id == person.party_id;
    }

    @Override
    public String toString() {
        // TODO remove this when devId is deprecated.
        Long sessionId = devId < 0 ? party_id : devId;

        return "{name='" + getPersonalAndFamilyNames() + "'" +
                " id=" + sessionId +
                '}';
    }

    public String getPersonalAndFamilyNames() {
        return getPersonalName() + " " + getFamilyName();
    }

    public Long getDevId() {
        return devId;
    }
}
