package com.futuredyme.Data.Registry;

import java.util.Set;

// Stores a registry of entries type T. Responsible for basic content queries.
public interface SimpleRegistryQueries<T> {
    Set<T> getAllEntries();

    boolean add(T entry);

    boolean remove(T entry);

    boolean contains(T entry);
}
