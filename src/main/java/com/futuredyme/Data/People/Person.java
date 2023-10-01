package com.futuredyme.Data.People;

import jakarta.persistence.*;

import javax.lang.model.element.Name;
import java.util.*;

@Entity
public class Person {
    static int counter = 1;

    @Transient
    private int devId = -1;

    @Id @GeneratedValue
    private int id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE, CascadeType.REFRESH})
    private PersonName personalName;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE, CascadeType.REFRESH})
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

    public String getPersonalName() {
        return personalName.toString();
    }


    public String getFamilyName() {
        return familyName.toString();
    }

    public String getPersonalAndFamilyNames() {
        return getPersonalName() + " " + getFamilyName();
    }

    public String getMiddleNames() {
        if (middleNames.isEmpty()) return "";
        return String.join(" ", middleNames.stream().map(PersonName::toString).toList());
    }

    public String getFullName() {
        return getPersonalName() + " " + getMiddleNames() + " " + getFamilyName();
    }

    public void setPersonalName(String personalName) {
        this.personalName = PersonName.Factory.computeIfAbsent(personalName);
    }

    public void setFamilyName(String familyName) {
        this.familyName = PersonName.Factory.computeIfAbsent(familyName);
    }

    public void addMiddleName(String middleName) {
        middleNames.add(PersonName.Factory.computeIfAbsent(middleName));
    }


    @Override
    public String toString() {
        return "{name='" + getPersonalAndFamilyNames() + "'" +
                " id=" + id +
                '}';
    }

    public int getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person person)) return false;

        // TODO remove this transient identity option before production.
        if (devId >= 0 && person.devId >= 0) return devId == person.devId;

        return id == person.id;
    }

    @Override
    public int hashCode() {
        // TODO remove this transient identity option before production.
        if (devId >= 0 ) return Objects.hash(devId);

        return Objects.hash(id);
    }

    public int getDevId() {
        return devId;
    }

    public void setMiddleNames(List<PersonName> list) {
        middleNames.clear();
        middleNames.addAll(list);
    }
}
