package com.futuredyme.Data.People;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public abstract class Person {

    private static final AtomicInteger personIDCounter = new AtomicInteger();

    private final int id;
    private final String firstName;

    private final List<String> middleNames = new ArrayList<>();

    private final String lastName;

    public Person(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
        id = personIDCounter.incrementAndGet();
    }

    public String getFirstName() {
        return firstName;
    }


    public String getLastName() {
        return lastName;
    }

    public String getFirstAndLastNames() {
        return firstName + " " + lastName;
    }

    public String getMiddleNames() {
        return String.join(" ", middleNames);
    }

    public String getFullName() {
        return firstName + " " + getMiddleNames() + " " + lastName;
    }


    @Override
    public String toString() {
        return "{" + this.getClass() + ": " +
                "name='" + getFirstAndLastNames() + "'" +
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
        return id == person.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
