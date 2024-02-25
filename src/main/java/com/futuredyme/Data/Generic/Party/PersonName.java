package com.futuredyme.Data.Generic.Party;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@Entity
@Table(name = "person_name")
@Audited
public class PersonName implements Comparable<PersonName>{

    @Id
    @GeneratedValue
    private Integer id;

    private String value;

    protected PersonName() {
    }

    public PersonName(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public int compareTo(@NotNull PersonName o) {
        if (this.equals(o)) return 0;
        else return this.value.compareTo(o.getValue());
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
        return Objects.equals(value, name1.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
