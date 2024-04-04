package com.futuredyme.Entities.Party.Person;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;

@Entity
@Table(name = "person_name")
@Audited
public class PersonName {

    @Id
    @GeneratedValue
    private Long id;

    private String value = "";

    protected PersonName() {
    }

    public PersonName(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }



    private String getValue() {
        return value;
    }

    /**
     * Internal factory class used to enforce single-instance name objects, preventing string ID clashes.
     * Will be deprecated in a production deployment.
     * */
    public static class Factory {
        private static final Map<String, PersonName> nameMap = new HashMap<>();

        public static PersonName computeIfAbsent(String nameAsString) {
            return nameMap.computeIfAbsent(nameAsString, k -> new PersonName(nameAsString));
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PersonName name1)) return false;
        if (id==null) return Objects.equals(value, name1.getValue());
        else return id.equals(name1.getId());
    }

    private Long getId() {
        return id;
    }

    @Override
    public int hashCode() {
        if (id != null) return id.hashCode();
        return Objects.hash(value);
    }

    public enum PersonNameStrategy {
        FAMILY_NAME_FIRST_PERSONAL_NAME_SECOND,
        PERSONAL_NAME_FIRST_FAMILY_NAME_LAST
    }
}

