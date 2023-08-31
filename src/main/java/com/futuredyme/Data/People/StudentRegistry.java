package com.futuredyme.Data.People;

import com.futuredyme.Data.Registry.RegistryReadQueries;
import com.futuredyme.Data.Registry.RegistryWriteQueries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class StudentRegistry implements RegistryReadQueries<Student>, RegistryWriteQueries<Student> {
    private final Set<Student> studentList = new HashSet<>();

    public StudentRegistry() {
    }

    @Override
    public Set<Student> getAllEntries() {
        return new HashSet<>(this.studentList);
    }

    @Override
    public boolean contains(Student entry) {
        return false;
    }

    @Override
    public boolean addEntry(Student entry) {
        return this.studentList.add(entry);
    }

    @Override
    public boolean removeEntry(Student entry) {
        return this.studentList.remove(entry);
    }
}
