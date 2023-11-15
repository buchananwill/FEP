package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import jakarta.persistence.*;

import java.util.*;

@NamedEntityGraph(
        name = EntityGraphNames.GRAPH_PERSON_WITH_FIRST_AND_LAST_NAMES,
        attributeNodes = {
                @NamedAttributeNode(value = "party_id"),
                @NamedAttributeNode(value = "personalName", subgraph = "subgraph.personalName"),
                @NamedAttributeNode(value = "familyName", subgraph = "subgraph.familyName"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.personalName",
                        attributeNodes = {
                                @NamedAttributeNode(value = "value")
                        }
                ),
                @NamedSubgraph(
                        name = "subgraph.familyName",
                        attributeNodes = {
                                @NamedAttributeNode(value = "value")
                        }
                )
        }
)

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class Person extends Party{

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REFRESH}, fetch = FetchType.LAZY)
    private PersonName personalName;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REFRESH}, fetch = FetchType.LAZY)
    private PersonName familyName;

    /** Compiler doesn't like these annotations - but they've been tested and work fine.
     * */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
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
    }

    public Person(PersonName personalName, PersonName familyName) {
        this.personalName = personalName;
        this.familyName = familyName;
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


    @Override
    public String toString() {

        return "{name='" + getPersonalAndFamilyNames() + "'" +
                " id=" + party_id +
                '}';
    }

    public String getPersonalAndFamilyNames() {
        return getPersonalName() + " " + getFamilyName();
    }
}
