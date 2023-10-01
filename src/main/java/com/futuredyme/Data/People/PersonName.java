package com.futuredyme.Data.People;

import jakarta.persistence.*;

import java.util.*;

@Entity
public class PersonName {

    @Id
    private String name;

    public PersonName() {
    }

    public PersonName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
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
        return Objects.equals(name, name1.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
