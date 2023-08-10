package com.futuredyme.Data.EducationScheduling.Cycle;

import java.util.Set;

// Stores a registry of entries type T. Responsible for basic content queries.
public interface SimpleRegistryQueries<T> {
    Set<T> getAllEntries();

    boolean addCycle(T entry);

    boolean removeCycle(T entry);

    boolean contains(T entry);
}
