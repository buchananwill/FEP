package com.futuredyme.Data.People;

import com.futuredyme.Data.Registry.RegistryReadQueries;

import java.util.HashSet;
import java.util.Set;

public class StudentRegistry {
    private final Set<Student> studentList = new HashSet<>();

    public StudentRegistry() {
    }


    public Set<Student> getAllEntries() {
        return new HashSet<>(this.studentList);
    }


    public boolean contains(Student entry) {
        return false;
    }


    public boolean addEntry(Student entry) {
        return this.studentList.add(entry);
    }


    public boolean removeEntry(Student entry) {
        return this.studentList.remove(entry);
    }
}
